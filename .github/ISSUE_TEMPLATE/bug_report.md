---
name: Bug report
about: A crash, a false positive, a false negative, or a wrong file/line number
title: ""
labels: bug
assignees: ""
---

**What happened**

A clear description of the bug. If it's a lint finding, say whether it's a false positive
(flagged something that isn't actually an issue) or a false negative (missed something it
should have flagged), and include the rule id (e.g. `empty-catch-block`) if known.

**BeanShell/XML that triggers it**

```xml
<!-- The smallest <Source> block (or whole file) that reproduces this. If you can't share
     real IIQ rule content, a synthetic snippet that reproduces the same shape is fine. -->
```

**Command run**

```sh
java -jar beanshell-xml-linter.jar ...
```

**Expected vs. actual output**

**Version**

- Linter version/tag (or commit SHA if built from source):
- Java version (`java -version`):
- OS:
