package org.gh7035.ieumson.domain.auth.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.controller.dto.DeleteAccountRequest;
import org.gh7035.ieumson.domain.auth.exception.PasswordMismatchException;
import org.gh7035.ieumson.domain.auth.service.MemberAuthGetService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DeleteAccountUsecase {

    private final MemberAuthGetService memberAuthGetService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void execute(CustomUserDetails userDetails, DeleteAccountRequest request) {
        if (!passwordEncoder.matches(request.password(), userDetails.getPassword())) {
            throw new PasswordMismatchException();
        }

        Member member = memberAuthGetService.getById(userDetails.member().getId());
        member.leave();
    }
}
