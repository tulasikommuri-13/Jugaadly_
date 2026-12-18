// dto/AuthResponse.java
package com.jugaadly.market.dto;

public record AuthResponse(String token, String tokenType, long expiresInSeconds, UserResponse user) {}