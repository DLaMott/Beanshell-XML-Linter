---
name: Feature request
about: A new lint rule, CLI flag, or other enhancement
title: ""
labels: enhancement
assignees: ""
---

**What's the use case?**

What are you trying to catch or do that the linter doesn't support today?

**If this is a new lint rule**

- What pattern should it flag, and what's a real (or realistic) BeanShell snippet that
  should trigger it?
- What's a snippet that looks similar but should *not* trigger it? (Rules in this project
  are regex-over-masked-text, not dataflow analysis - see the README's "Adding a new rule"
  section - so false-positive risk on real-world IIQ exports is the main design constraint.)
- Suggested severity: WARNING (default for style/anti-pattern rules) or a case for why it
  needs to be different.

**Alternatives considered**

Is there a way to accomplish this with an existing flag/rule (e.g. `--disable`, a
`lint-disable-line` comment) that doesn't quite fit?
