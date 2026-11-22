package org.gh7035.ieumson.domain.member.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.controller.dto.ProfileResponse;
import org.gh7035.ieumson.domain.member.controller.dto.UpdateNameRequest;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.MemberCommandService;
import org.gh7035.ieumson.domain.member.service.MemberGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class UpdateNameUsecase {

    private final MemberGetService memberGetService;
    private final MemberCommandService memberCommandService;
    private final GetProfileUsecase getProfileUsecase;

    @Transactional
    public ProfileResponse execute(CustomUserDetails userDetails, UpdateNameRequest request) {
        Member member = memberGetService.get(userDetails);
        memberCommandService.changeName(member, request.name());
        return getProfileUsecase.execute(userDetails);
    }
}
