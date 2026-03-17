package com.populace.dto.request;

public record RegisterRequest(
    String businessName,
    String email,
    String password,
    String firstName,
    String lastName,
    String phone,
    String userType
) {}
