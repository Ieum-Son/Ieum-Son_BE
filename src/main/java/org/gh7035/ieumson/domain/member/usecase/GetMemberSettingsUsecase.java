package org.gh7035.ieumson.domain.member.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.controller.dto.SettingsResponse;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.MemberGetService;
import org.gh7035.ieumson.domain.member.usecase.util.MemberResponsesUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetMemberSettingsUsecase {

    private final MemberGetService memberGetService;
    private final MemberResponsesUsecase memberResponsesUsecase;

    @Transactional(readOnly = true)
    public SettingsResponse execute(CustomUserDetails userDetails) {
        Member member = memberGetService.get(userDetails);
        return memberResponsesUsecase.settings(memberGetService.findSettings(member));
    }
}
