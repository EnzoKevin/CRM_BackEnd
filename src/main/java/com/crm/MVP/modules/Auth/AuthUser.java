package com.crm.MVP.modules.Auth;

public record AuthUser(
        String id,
        String name,
        String email,
        String passwordHash,
        String role,
        String avatar) {}
