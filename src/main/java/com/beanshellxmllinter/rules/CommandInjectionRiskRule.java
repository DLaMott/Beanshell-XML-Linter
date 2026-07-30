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
 * Flags {@code Runtime.getRuntime().exec(...)} and {@code new ProcessBuilder(...)} (CWE-78):
 * shelling out from an IIQ rule to run an OS command is a common way user- or attribute-derived
 * strings end up interpreted by a shell. Flags every call site regardless of whether the
 * argument is actually attacker-influenced - this rule set has no dataflow analysis, so "audit
 * this" is the correct read, not "this is definitely exploitable".
 */
public final class CommandInjectionRiskRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile(
            "Runtime\\s*\\.\\s*getRuntime\\s*\\(\\s*\\)\\s*\\.\\s*exec\\s*\\(|new\\s+ProcessBuilder\\s*\\(");

    @Override
    public String id() {
        return "command-injection-risk";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        Matcher matcher = PATTERN.matcher(masked.masked());
        while (matcher.find()) {
            int localLine = LineIndex.lineAt(masked.masked(), matcher.start());
            int fileLine = LineMapper.mapLine(block.startLine(), localLine);
            findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                    "Executing an OS command here; verify no part of it is built from "
                            + "user- or attribute-derived input"));
        }
        return findings;
    }
}
