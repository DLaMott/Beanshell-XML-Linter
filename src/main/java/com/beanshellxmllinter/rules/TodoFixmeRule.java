package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.syntax.LineMapper;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.CommentSpan;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;
import com.beanshellxmllinter.tokenize.LineIndex;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Flags leftover TODO/FIXME comments as a quality signal. */
public final class TodoFixmeRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("\\b(TODO|FIXME)\\b", Pattern.CASE_INSENSITIVE);

    @Override
    public String id() {
        return "todo-fixme-comment";
    }

    @Override
    public Severity defaultSeverity() {
        return Severity.WARNING;
    }

    @Override
    public List<Finding> check(SourceBlock block, MaskResult masked) {
        List<Finding> findings = new ArrayList<>();
        String content = block.content();
        for (CommentSpan span : masked.commentSpans()) {
            String commentText = content.substring(span.startOffset(), Math.min(span.endOffset(), content.length()));
            Matcher matcher = PATTERN.matcher(commentText);
            if (matcher.find()) {
                int localLine = LineIndex.lineAt(content, span.startOffset());
                int fileLine = LineMapper.mapLine(block.startLine(), localLine);
                findings.add(new Finding(block.filePath(), fileLine, defaultSeverity(), id(),
                        "Leftover " + matcher.group(1).toUpperCase() + " comment"));
            }
        }
        return findings;
    }
}
