package com.hunterseeker.connection.domain;

public record User (
        String id,
        String email,
        String firstName,
        String lastName,
        UserRole role
) {}