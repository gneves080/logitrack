package com.logitrack.auth.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
