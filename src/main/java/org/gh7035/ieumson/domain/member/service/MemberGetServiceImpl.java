package org.gh7035.ieumson.domain.member.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;
import org.gh7035.ieumson.domain.member.repository.MemberRepository;
import org.gh7035.ieumson.domain.member.repository.MemberSettingsRepository;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberGetServiceImpl implements MemberGetService {

    private final MemberRepository memberRepository;
    private final MemberSettingsRepository memberSettingsRepository;

    @Override
    public Member get(CustomUserDetails userDetails) {
        return memberRepository.findById(userDetails.member().getId())
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.MEMBER_NOT_FOUND));
    }

    @Override
    public MemberSettings findSettings(Member member) {
        return memberSettingsRepository.findByMember(member)
                .orElseGet(() -> MemberSettings.of(member));
    }
}
