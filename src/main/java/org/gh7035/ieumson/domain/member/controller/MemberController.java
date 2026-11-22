package org.gh7035.ieumson.domain.member.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.controller.dto.ProfileResponse;
import org.gh7035.ieumson.domain.member.controller.dto.SettingsResponse;
import org.gh7035.ieumson.domain.member.controller.dto.UpdateSettingsRequest;
import org.gh7035.ieumson.domain.member.usecase.GetMemberSettingsUsecase;
import org.gh7035.ieumson.domain.member.usecase.GetProfileUsecase;
import org.gh7035.ieumson.domain.member.usecase.UpdateMemberSettingsUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Member", description = "마이페이지·설정 API")
@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final GetProfileUsecase getProfileUsecase;
    private final GetMemberSettingsUsecase getMemberSettingsUsecase;
    private final UpdateMemberSettingsUsecase updateMemberSettingsUsecase;

    @Operation(summary = "내 정보 조회", description = "프로필 사진, 이름, 이메일, 금조각, 스트릭. FUNC-007-09")
    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public ProfileResponse getMe(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return getProfileUsecase.execute(userDetails);
    }

    @Operation(summary = "설정 조회", description = "다크모드, 학습 알림. FUNC-007-01, FUNC-007-04")
    @GetMapping("/me/settings")
    @ResponseStatus(HttpStatus.OK)
    public SettingsResponse getSettings(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return getMemberSettingsUsecase.execute(userDetails);
    }

    @Operation(summary = "설정 변경", description = "전달한 필드만 변경한다. FUNC-007-01, FUNC-007-04")
    @PatchMapping("/me/settings")
    @ResponseStatus(HttpStatus.OK)
    public SettingsResponse updateSettings(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody @Valid UpdateSettingsRequest request
    ) {
        return updateMemberSettingsUsecase.execute(userDetails, request);
    }
}
