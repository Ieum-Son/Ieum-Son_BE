package org.gh7035.ieumson.domain.auth.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.exception.DuplicateMemberException;
import org.gh7035.ieumson.domain.auth.exception.EmailAlreadyExistsException;
import org.gh7035.ieumson.domain.auth.exception.LoginIdAlreadyExistsException;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.repository.MemberRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MemberAuthCommandServiceImpl implements MemberAuthCommandService {

    private final MemberRepository memberRepository;

    @Override
    public Member save(Member member) {
        try {
            return memberRepository.saveAndFlush(member);
        } catch (DataIntegrityViolationException e) {
            String message = String.valueOf(e.getMostSpecificCause().getMessage())
                    .toLowerCase(Locale.ROOT);
            if (message.contains("login_id")) {
                throw new LoginIdAlreadyExistsException(e);
            }
            if (message.contains("email")) {
                throw new EmailAlreadyExistsException(e);
            }
            throw new DuplicateMemberException(e);
        }
    }
}
