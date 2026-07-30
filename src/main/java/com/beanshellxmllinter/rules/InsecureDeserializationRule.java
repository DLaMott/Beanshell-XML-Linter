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
 * Flags {@code new ObjectInputStream(...)} and {@code .readObject(...)} (CWE-502): deserializing
 * a Java object graph from untrusted/unverified bytes lets an attacker execute arbitrary code via
 * gadget chains in whatever's on the classpath. Flags the construct regardless of where the bytes
 * came from, same as the rest of this rule set - see it as "audit this," not "this is exploitable."
 */
public final class InsecureDeserializationRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("new\\s+ObjectInputStream\\s*\\(|\\.\\s*readObject\\s*\\(");

    @Override
    public String id() {
        return "insecure-deserialization";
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
                    "Deserializing Java objects from untrusted bytes can lead to remote code "
                            + "execution via gadget chains; verify the source is trusted"));
        }
        return findings;
    }
}
