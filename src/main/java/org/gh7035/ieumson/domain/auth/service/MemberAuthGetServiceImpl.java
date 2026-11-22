package org.gh7035.ieumson.domain.auth.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.exception.EmailAlreadyExistsException;
import org.gh7035.ieumson.domain.auth.exception.LoginFailedException;
import org.gh7035.ieumson.domain.auth.exception.LoginIdAlreadyExistsException;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.repository.MemberRepository;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberAuthGetServiceImpl implements MemberAuthGetService {

    private final MemberRepository memberRepository;

    @Override
    public Member getByLoginIdForLogin(String loginId) {
        return memberRepository.findByLoginId(loginId)
                .orElseThrow(LoginFailedException::new);
    }

    @Override
    public Member getById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.MEMBER_NOT_FOUND));
    }

    @Override
    public void verifyEmailUnused(String email) {
        if (memberRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }
    }

    @Override
    public void verifyLoginIdUnused(String loginId) {
        if (memberRepository.existsByLoginId(loginId)) {
            throw new LoginIdAlreadyExistsException();
        }
    }
}
