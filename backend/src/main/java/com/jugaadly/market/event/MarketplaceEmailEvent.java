package com.jugaadly.market.event;

public record MarketplaceEmailEvent(String recipient, String subject, String body) {}
