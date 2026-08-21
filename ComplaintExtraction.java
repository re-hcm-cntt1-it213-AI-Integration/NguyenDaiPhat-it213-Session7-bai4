package com.example.ai.complaint;

public record ComplaintExtraction(
    String orderCode,
    String issueType,
    int delayHours,
    String customerDemand,
    boolean requiresUrgentEscalation
) {}