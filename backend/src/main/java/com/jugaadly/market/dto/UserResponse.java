
package com.jugaadly.market.dto;

import java.time.LocalDateTime;

public record UserResponse(
    Long id,
    String name,
    String email,
    String phone,
    String role,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
