package com.jugaadly.market.dto;

public record AdminOverviewResponse(long totalUsers, long pendingFlags,
        long activeExchangeIssues, long openExchangeVerifications,
        long resolvedFlags, long resolvedExchangeIssues) {}
