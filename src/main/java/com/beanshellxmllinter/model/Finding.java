package com.beanshellxmllinter.model;

public record Finding(String filePath, int line, Severity severity, String ruleId, String message) {
}
