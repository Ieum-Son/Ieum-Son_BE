package org.gh7035.ieumson.domain.member.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.controller.dto.SettingsResponse;
import org.gh7035.ieumson.domain.member.controller.dto.UpdateSettingsRequest;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;
import org.gh7035.ieumson.domain.member.service.MemberCommandService;
import org.gh7035.ieumson.domain.member.service.MemberGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UpdateMemberSettingsUsecase {

    private final MemberGetService memberGetService;
    private final MemberCommandService memberCommandService;

    @Transactional
    public SettingsResponse execute(CustomUserDetails userDetails, UpdateSettingsRequest request) {
        Member member = memberGetService.get(userDetails);
        MemberSettings settings = memberCommandService.getOrCreateSettings(member);
        memberCommandService.updateSettings(settings, request.darkMode(), request.alarmEnabled());
        return new SettingsResponse(settings.isDarkMode(), settings.isAlarmEnabled());
    }
}
