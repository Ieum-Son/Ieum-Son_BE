package org.gh7035.ieumson.domain.member.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentMemberFinder {

    private final MemberGetService memberGetService;

    public Member get(CustomUserDetails userDetails) {
        return memberGetService.get(userDetails);
    }
}
