package org.gh7035.ieumson.domain.member.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.controller.dto.ProfileResponse;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.MemberGetService;
import org.gh7035.ieumson.domain.member.usecase.util.MemberResponsesUsecase;
import org.gh7035.ieumson.domain.progress.service.streak.StreakGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetProfileUsecase {

    private final MemberGetService memberGetService;
    private final StreakGetService streakGetService;
    private final MemberResponsesUsecase memberResponsesUsecase;

    @Transactional(readOnly = true)
    public ProfileResponse execute(CustomUserDetails userDetails) {
        Member member = memberGetService.get(userDetails);
        return memberResponsesUsecase.profile(member, streakGetService.currentStreak(member));
    }
}
