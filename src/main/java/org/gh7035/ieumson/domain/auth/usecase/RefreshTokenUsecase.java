package org.gh7035.ieumson.domain.auth.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.controller.dto.TokenResponse;
import org.gh7035.ieumson.domain.auth.service.RefreshTokenCommandService;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.TokenException;
import org.gh7035.ieumson.global.security.jwt.JwtProperties;
import org.gh7035.ieumson.global.security.jwt.JwtTokenProvider;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RefreshTokenUsecase {

    private final RefreshTokenCommandService refreshTokenCommandService;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    public TokenResponse execute(String refreshToken) {
        String loginId = jwtTokenProvider.getLoginIdFromRefreshToken(refreshToken);

        String newAccessToken = jwtTokenProvider.generateAccessToken(loginId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(loginId);
        long ttlMs = jwtProperties.getRefreshTokenExpiry();

        int result = refreshTokenCommandService.rotateIfMatches(
                loginId, refreshToken, newRefreshToken, ttlMs);

        if (result == -1) {
            throw new BusinessException(GlobalErrorCode.REFRESH_TOKEN_NOT_FOUND);
        }
        if (result == 0) {
            throw new TokenException(GlobalErrorCode.INVALID_TOKEN);
        }

        return new TokenResponse(newAccessToken, newRefreshToken);
    }
}
