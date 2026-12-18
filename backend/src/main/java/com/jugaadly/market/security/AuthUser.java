package com.jugaadly.market.security;

import com.jugaadly.market.enums.Role;

public record AuthUser(Long id, String email, Role role) {}