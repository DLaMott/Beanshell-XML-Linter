package com.beanshellxmllinter.syntax;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LineMapperTest {

    @ParameterizedTest
    @CsvSource({
            // sourceStartLine, bshLine, expectedFileLine
            "4, 1, 4",
            "4, 4, 7",
            "4, 102, 105",
            "1, 1, 1",
            "10, 5, 14",
    })
    void mapsContentLineToFileLine(int sourceStartLine, int bshLine, int expectedFileLine) {
        assertEquals(expectedFileLine, LineMapper.mapLine(sourceStartLine, bshLine));
    }

    @ParameterizedTest
    @CsvSource({
            "4, 0",
            "4, -1",
    })
    void fallsBackToSourceStartLineForUnknownBshLine(int sourceStartLine, int bshLine) {
        assertEquals(sourceStartLine, LineMapper.mapLine(sourceStartLine, bshLine));
    }
}
