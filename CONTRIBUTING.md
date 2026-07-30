# Contributing

## Prerequisites

- JDK 17
- Maven 3.6+
- Docker (optional - only needed to build/test the container image itself)

## Building and testing

```sh
mvn -B test      # compile + run the full JUnit suite
mvn -B package    # also produce the runnable target/beanshell-xml-linter.jar
```

No local JDK/Maven? The same commands work unmodified in a container:

```sh
docker run --rm -v "$(pwd)":/build -w /build maven:3.9-eclipse-temurin-17 mvn -B test
```

## Project layout

```
src/main/java/com/beanshellxmllinter/
├── Main.java, LintRunner.java   entrypoint and pipeline wiring
├── cli/                          argument parsing
├── extract/                      SAX-based <Source> extraction from IIQ XML
├── syntax/                       real BeanShell parser wrapper + line-number mapping
├── rules/                        pluggable style/anti-pattern rules (see README)
├── tokenize/                     comment/string masking shared by rules
├── model/                        Finding, Severity
├── discovery/                    recursive *.xml file discovery
└── report/                       stdout formatting + exit code
```

`src/test/resources/examples/` holds the real SailPoint IIQ Rule XML fixtures the test suite is built around (plus one synthetic file with a deliberate syntax error - see the comment at the top of `EndToEndLintTest`). If you're testing a change against real-world BeanShell, prefer adding to or exercising these over inventing a synthetic string.

## Adding a lint rule

See the ["Adding a new style/anti-pattern rule"](README.md#adding-a-new-styleanti-pattern-rule) section in the README - it covers the `LintRule` interface, the shared comment/string masking pass, and the conventions the existing rules follow (rule id format, default severity, testing against real fixtures).

## The vendored BeanShell dependency

The real BeanShell parser (not a reimplemented grammar) is core to this project's whole premise. It's vendored at `local-repo/org/apache-extras/beanshell/bsh/2.1.1/` rather than pulled from a normal repository - the `bsh.version` property comment at the top of `pom.xml` explains why (short version: nothing newer than an old 2.0b6 is on Maven Central, and the actively-maintained fork's JitPack build is broken). Don't "fix" this by switching back to a plain Central coordinate without re-reading that comment - it documents two approaches that were tried and didn't work, so they don't need to be re-discovered.

If you find real IIQ BeanShell that this parser rejects (a false positive), first check `GrammarCoverageTest` - it documents the known grammar gaps (diamond operator, nested generics, try-with-resources). If it's not already documented there, that's useful to add regardless of whether it gets fixed.

## Pull requests

- Add or update tests for any behavior change - `EndToEndLintTest` for end-to-end rule/syntax-checker behavior, unit tests closer to the specific class otherwise.
- Run `mvn -B test` before opening a PR.
- If you change what a CLI flag or rule does, update the README.
