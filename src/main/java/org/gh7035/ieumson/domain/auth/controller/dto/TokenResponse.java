package org.gh7035.ieumson.domain.auth.controller.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
