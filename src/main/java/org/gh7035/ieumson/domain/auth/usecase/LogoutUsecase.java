package org.gh7035.ieumson.domain.auth.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.service.RefreshTokenCommandService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LogoutUsecase {

    private final RefreshTokenCommandService refreshTokenCommandService;

    public void execute(String loginId) {
        refreshTokenCommandService.delete(loginId);
    }
}
