package org.gh7035.ieumson.domain.auth.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.model.RefreshToken;
import org.gh7035.ieumson.domain.auth.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenCommandServiceImpl implements RefreshTokenCommandService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public void issue(String loginId, String refreshToken, long ttlMs) {
        refreshTokenRepository.save(RefreshToken.builder()
                .loginId(loginId)
                .refreshToken(refreshToken)
                .expireTime(ttlMs)
                .build());
    }

    @Override
    public void delete(String loginId) {
        refreshTokenRepository.deleteById(loginId);
    }

    @Override
    public int rotateIfMatches(String loginId, String expectedToken, String newToken, long ttlMs) {
        return refreshTokenRepository.rotateIfMatches(loginId, expectedToken, newToken, ttlMs);
    }
}
