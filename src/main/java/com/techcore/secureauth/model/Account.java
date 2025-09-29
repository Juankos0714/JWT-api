package com.techcore.secureauth.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("system_accounts")
public record Account(
        @Id Long id,
        String username,
        String password,
        String email,
        String role,
        String resetToken,
        java.time.LocalDateTime resetTokenExpiry
) {}