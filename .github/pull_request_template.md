## What does this change and why?

## Checklist

- [ ] `mvn -B test` passes locally
- [ ] Tests added/updated for the behavior change (`EndToEndLintTest` for end-to-end
      rule/syntax-checker behavior, a closer unit test otherwise)
- [ ] If a CLI flag's or a rule's behavior changed, `README.md` is updated
- [ ] If this adds a new lint rule: it's registered in `RuleRegistry.BUILTIN_RULES`, its id
      is kebab-case, and it's tested against a real fixture where possible (see
      `src/test/resources/examples/`)
