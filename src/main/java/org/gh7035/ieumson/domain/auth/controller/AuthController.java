package org.gh7035.ieumson.domain.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.controller.dto.DeleteAccountRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.LoginRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.ProfileImageResponse;
import org.gh7035.ieumson.domain.auth.controller.dto.RefreshRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.SignUpRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.TokenResponse;
import org.gh7035.ieumson.domain.auth.controller.dto.VerifyCodeRequest;
import org.gh7035.ieumson.domain.auth.controller.dto.VerifyRequest;
import org.gh7035.ieumson.domain.auth.usecase.DeleteAccountUsecase;
import org.gh7035.ieumson.domain.auth.usecase.LoginUsecase;
import org.gh7035.ieumson.domain.auth.usecase.LogoutUsecase;
import org.gh7035.ieumson.domain.auth.usecase.RefreshTokenUsecase;
import org.gh7035.ieumson.domain.auth.usecase.SignupUsecase;
import org.gh7035.ieumson.domain.auth.usecase.VerifyCodeUsecase;
import org.gh7035.ieumson.domain.auth.usecase.VerifyEmailUsecase;
import org.gh7035.ieumson.domain.member.controller.dto.UpdateNameRequest;
import org.gh7035.ieumson.domain.member.controller.dto.ProfileResponse;
import org.gh7035.ieumson.domain.member.usecase.UpdateNameUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Auth", description = "회원가입·로그인·토큰 API. FUNC-008, FUNC-003")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUsecase loginUsecase;
    private final RefreshTokenUsecase refreshTokenUsecase;
    private final SignupUsecase signupUsecase;
    private final VerifyEmailUsecase verifyEmailUsecase;
    private final VerifyCodeUsecase verifyCodeUsecase;
    private final LogoutUsecase logoutUsecase;
    private final DeleteAccountUsecase deleteAccountUsecase;
    private final UpdateNameUsecase updateNameUsecase;

    @Operation(summary = "회원가입", description = "이메일 인증 완료 후 프로필 이미지와 함께 가입한다. FUNC-008, FUNT-008-01")
    @SecurityRequirements
    @PostMapping(value = "/signup", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileImageResponse signUp(
            @Valid @ModelAttribute SignUpRequest request,
            @RequestParam("image") MultipartFile image
    ) {
        return signupUsecase.execute(request, image);
    }

    @Operation(summary = "이메일 인증 코드 발송", description = "FUNC-008")
    @SecurityRequirements
    @PostMapping("/verify")
    @ResponseStatus(HttpStatus.OK)
    public void verifyEmail (@RequestBody @Valid VerifyRequest request, HttpServletRequest httpRequest) {
        verifyEmailUsecase.execute(request, extractClientIp(httpRequest));
    }

    @Operation(summary = "이메일 인증 코드 확인", description = "FUNC-008")
    @SecurityRequirements
    @PostMapping("/code")
    @ResponseStatus(HttpStatus.OK)
    public void verifyCode (@RequestBody @Valid VerifyCodeRequest request, HttpServletRequest httpRequest) {
        verifyCodeUsecase.execute(request, extractClientIp(httpRequest));
    }

    @Operation(summary = "로그인", description = "FUNC-003-01")
    @SecurityRequirements
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public TokenResponse login(@RequestBody @Valid LoginRequest request, HttpServletRequest httpRequest) {
        return loginUsecase.execute(request, extractClientIp(httpRequest));
    }

    @Operation(summary = "토큰 재발급", description = "Refresh Token rotation")
    @SecurityRequirements
    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public TokenResponse refresh(@RequestBody @Valid RefreshRequest request) {
        return refreshTokenUsecase.execute(request.refreshToken());
    }

    @Operation(summary = "로그아웃")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal CustomUserDetails userDetails) {
        logoutUsecase.execute(userDetails.getUsername());
    }

    @Operation(summary = "회원 탈퇴")
    @DeleteMapping("/account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid DeleteAccountRequest request
    ) {
        deleteAccountUsecase.execute(userDetails, request);
    }

    @Operation(summary = "이름 재설정", description = "FUNC-007-02")
    @PatchMapping("/rename")
    @ResponseStatus(HttpStatus.OK)
    public ProfileResponse rename(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UpdateNameRequest request
    ) {
        return updateNameUsecase.execute(userDetails, request);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }
}
