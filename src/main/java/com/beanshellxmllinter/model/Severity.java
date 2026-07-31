package com.beanshellxmllinter.model;

/** Severity of a {@link Finding}. */
public enum Severity {
    /** Fails the run only if {@code --fail-on-warning} was passed. Default for style/anti-pattern rules. */
    WARNING,
    /** Always fails the run. Reserved for syntax/XML-parse failures - never a rule's {@code defaultSeverity()}. */
    ERROR
}
