package org.gh7035.ieumson.domain.auth.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.controller.dto.LoginRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.TokenResponse;
import org.gh7035.ieumson.domain.auth.exception.EmailNotVerifiedException;
import org.gh7035.ieumson.domain.auth.exception.LoginFailedException;
import org.gh7035.ieumson.domain.auth.service.MemberAuthGetService;
import org.gh7035.ieumson.domain.auth.service.RefreshTokenCommandService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.global.security.jwt.JwtProperties;
import org.gh7035.ieumson.global.security.jwt.JwtTokenProvider;
import org.gh7035.ieumson.infrastructure.redis.RedisRateLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class LoginUsecase {

    private static final String LOGIN_RATE_IP_KEY_PREFIX = "auth:login:rate:ip:";
    private static final String LOGIN_RATE_LOGIN_ID_KEY_PREFIX = "auth:login:rate:loginId:";

    private final MemberAuthGetService memberAuthGetService;
    private final RefreshTokenCommandService refreshTokenCommandService;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;
    private final RedisRateLimiter redisRateLimiter;

    @Value("${app.login.max-requests-per-ip:20}")
    private long maxRequestsPerIp;

    @Value("${app.login.max-requests-per-login-id:10}")
    private long maxRequestsPerLoginId;

    @Value("${app.login.rate-limit-window-seconds:300}")
    private long rateLimitWindowSeconds;

    @Transactional(readOnly = true)
    public TokenResponse execute(LoginRequest request, String clientIp) {
        redisRateLimiter.check(
                LOGIN_RATE_LOGIN_ID_KEY_PREFIX + request.loginId(),
                maxRequestsPerLoginId,
                rateLimitWindowSeconds
        );
        if (clientIp != null && !clientIp.isBlank()) {
            redisRateLimiter.check(
                    LOGIN_RATE_IP_KEY_PREFIX + clientIp,
                    maxRequestsPerIp,
                    rateLimitWindowSeconds
            );
        }

        Member member = memberAuthGetService.getByLoginIdForLogin(request.loginId());
        if (!passwordEncoder.matches(request.password(), member.getPassword())) {
            throw new LoginFailedException();
        }
        if (!member.isEmailVerified()) {
            throw new EmailNotVerifiedException();
        }

        String accessToken = jwtTokenProvider.generateAccessToken(member.getLoginId());
        String refreshToken = jwtTokenProvider.generateRefreshToken(member.getLoginId());
        refreshTokenCommandService.issue(member.getLoginId(), refreshToken, jwtProperties.getRefreshTokenExpiry());

        return new TokenResponse(accessToken, refreshToken);
    }
}
