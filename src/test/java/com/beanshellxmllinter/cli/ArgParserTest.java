package com.beanshellxmllinter.cli;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ArgParserTest {

    @Test
    void changedSinceRefIsNullByDefault() {
        CliArgs args = ArgParser.parse(new String[] {"rules/"});
        assertNull(args.changedSinceRef());
        assertEquals(Path.of("rules/"), args.targets().get(0));
    }

    @Test
    void changedSinceRefIsCaptured() {
        CliArgs args = ArgParser.parse(new String[] {"--changed-since", "origin/main", "rules/"});
        assertEquals("origin/main", args.changedSinceRef());
    }

    @Test
    void changedSinceWithoutValueThrows() {
        ArgParser.ArgParseException e = assertThrows(ArgParser.ArgParseException.class,
                () -> ArgParser.parse(new String[] {"rules/", "--changed-since"}));
        assertEquals("--changed-since requires a git ref argument", e.getMessage());
    }
}
