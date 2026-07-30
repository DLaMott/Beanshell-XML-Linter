package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.syntax.LineMapper;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.LineIndex;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flags {@code DocumentBuilderFactory}/{@code SAXParserFactory}/{@code XMLInputFactory} creation
 * that isn't paired with disabling external entity resolution anywhere in the same block
 * (CWE-611): parsing attacker-supplied XML without disabling DTDs/external entities is the
 * classic XXE vector - the same one this project's own SourceExtractor defends against.
 *
 * This is a block-level heuristic, not a per-call-site proof: if *any* recognized hardening
 * indicator appears anywhere in the block, every factory creation in that block is treated as
 * handled and none are flagged, rather than trying to prove which specific instance it guards.
 *
 * The hardening indicators (feature URI strings like "disallow-doctype-decl") live inside
 * string literals in real code, so that check runs against the *original* (unmasked) content -
 * same tradeoff as {@link HardcodedSecretRule}.
 */
public final class XxeRiskRule implements LintRule {

    private static final Pattern FACTORY = Pattern.compile(
            "\\b(DocumentBuilderFactory|SAXParserFactory|XMLInputFactory)\\s*\\.\\s*newInstance\\s*\\(");

    private static final Pattern HARDENING_INDICATOR = Pattern.compile(
            "disallow-doctype-decl|external-general-entities|external-parameter-entities|"
                    + "load-external-dtd|IS_SUPPORTING_EXTERNAL_ENTITIES|SUPPORT_DTD|"
                    + "setExpandEntityReferences\\s*\\(\\s*false");

    @Override
    public String id() {
        return "xxe-risk";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        if (HARDENING_INDICATOR.matcher(block.content()).find()) {
            return List.of();
        }

        String text = masked.masked();
        List<Finding> findings = new ArrayList<>();
        Matcher matcher = FACTORY.matcher(text);
        while (matcher.find()) {
            int localLine = LineIndex.lineAt(text, matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    matcher.group(1) + " created without disabling external entity resolution "
                            + "(XXE risk) anywhere in this block"));
        }
        return findings;
    }
}
