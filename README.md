# Beanshell-XML-Linter

Sailpoint IIQ devs need a good way to lint BeanShell embedded in XML config files (Rules, Workflow steps, Forms, and anything else that carries a `<Source>` block). There wasn't one, so this is one approach: a CLI that extracts embedded BeanShell from IIQ XML and checks it with the real BeanShell parser, meant to run both locally and as a CI gate.

## What it checks

- **Syntax** - every `<Source>` block is parsed with the actual BeanShell parser (not a reimplemented grammar), so acceptance matches what BeanShell itself would accept.
- **A small starter set of style/anti-pattern rules** - empty catch blocks, overly broad `catch (Exception|Throwable)`, `System.exit(...)` calls, apparent hardcoded credentials, and leftover `TODO`/`FIXME` comments.

Known limitation: the vendored BeanShell parser (2.1.1, the newest version with an official pre-built release - see the `bsh.version` property comment in `pom.xml` for the full story) cannot parse the diamond operator (`new ArrayList<>()`), nested generics (`Map<String, List<String>>`), or try-with-resources. Real IIQ rules using those constructs will currently produce a `bsh-syntax-error` false positive. This is a real gap in the wider BeanShell ecosystem, not something this project papered over - see `GrammarCoverageTest` for exactly what's covered.

## Usage

Build and run:

```sh
mvn -B package
java -jar target/beanshell-xml-linter.jar path/to/rules/ # file or directory, searched recursively for *.xml
java -jar target/beanshell-xml-linter.jar path/to/rules/ --fail-on-warning
java -jar target/beanshell-xml-linter.jar path/to/rules/ --disable empty-catch-block --disable todo-fixme-comment
```

Output is plain text to stdout, one line per finding:

```
examples/example copy 2.xml:74: [WARNING] [empty-catch-block] Empty catch block silently swallows exceptions
examples/example copy 3.xml:1: [ERROR] [xml-not-well-formed] Content is not allowed in prolog.

1 error(s), 4 warning(s) across 6 file(s) scanned
```

Exit code is non-zero if any `ERROR`-severity finding exists (syntax errors, XML parse failures), or if any `WARNING` exists and `--fail-on-warning` was passed.

Or via Docker:

```sh
docker build -t beanshell-xml-linter .
docker run --rm -v "$(pwd)/examples:/workspace" beanshell-xml-linter /workspace
```

### CI

See [`.github/workflows/lint.yml`](.github/workflows/lint.yml) and [`.gitlab-ci.yml`](.gitlab-ci.yml) for ready-to-adapt pipeline configs (build-from-source and pre-built-image options for both).

## Running the test suite

```sh
mvn -B test
```

## Adding a new style/anti-pattern rule

Rules live in `src/main/java/com/beanshellxmllinter/rules/` and implement the `LintRule` interface:

```java
public interface LintRule {
    String id();
    Severity defaultSeverity();
    List<Finding> check(SourceBlock block, MaskResult masked);
}
```

- `block` is the extracted `<Source>` block: `block.content()` is the raw BeanShell text, `block.filePath()` and `block.startLine()` are needed for mapping a match back to a real file/line.
- `masked` is `block.content()` with comment and string-literal *contents* blanked out (same length, same newlines, so line numbers still line up) - computed once per block and shared across all rules, so match against `masked.masked()` instead of `block.content()` unless your rule specifically needs to see inside strings/comments (see `HardcodedSecretRule`, which needs the string value, and `TodoFixmeRule`, which needs comment text via `masked.commentSpans()`).

The existing rules are all regex-over-masked-text, which is enough for anything expressible as a token/phrase pattern. A minimal example - flagging bare `printStackTrace()` calls:

```java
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

public final class PrintStackTraceRule implements LintRule {

    private static final Pattern PATTERN = Pattern.compile("\\.printStackTrace\\s*\\(");

    @Override
    public String id() {
        return "print-stack-trace";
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
                    "printStackTrace() writes to stderr instead of the IIQ logger"));
        }
        return findings;
    }
}
```

Then register it in `RuleRegistry.BUILTIN_RULES` (`src/main/java/com/beanshellxmllinter/rules/RuleRegistry.java`) so it's picked up by default and disableable via `--disable print-stack-trace`.

A few conventions to follow, based on the existing rules:

- **Rule ids are kebab-case and stable** - they're a public interface (`--disable <id>`), so don't rename one without good reason.
- **Default severity is `WARNING`** for style/anti-pattern rules; only the syntax/XML checks (`bsh-syntax-error`, `bsh-lexical-error`, `bsh-internal-error`, `xml-not-well-formed`) use `ERROR`, since those always fail the build regardless of `--fail-on-warning` and everything else shouldn't.
- **Match against `masked.masked()`**, not `block.content()`, unless you have a specific reason not to (see above) - otherwise your pattern will false-positive on the same text appearing inside a string literal or comment.
- **Test against real fixtures where possible.** `src/test/resources/examples/` has real (and one synthetic) SailPoint XML files; `EndToEndLintTest` is the place to add an assertion that your rule fires on real code, not just a hand-crafted snippet.
