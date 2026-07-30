package com.beanshellxmllinter.extract;

import java.util.List;

public sealed interface ExtractionResult {

    record Blocks(List<SourceBlock> blocks, List<String> warnings) implements ExtractionResult {
    }

    record NotWellFormed(String message, int line) implements ExtractionResult {
    }
}
