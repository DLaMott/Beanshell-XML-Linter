package com.beanshellxmllinter.rules;

import com.beanshellxmllinter.extract.SourceBlock;
import com.beanshellxmllinter.model.Finding;
import com.beanshellxmllinter.model.Severity;
import com.beanshellxmllinter.tokenize.CommentAndStringMasker.MaskResult;

import java.util.List;

public interface LintRule {

    String id();

    Severity defaultSeverity();

    /**
     * @param block  the original extracted source block (used for file path / line offset)
     * @param masked the pre-computed comment/string masking of block.content(), shared
     *               across all rules so the masking pass only runs once per block
     */
    List<Finding> check(SourceBlock block, MaskResult masked);
}
