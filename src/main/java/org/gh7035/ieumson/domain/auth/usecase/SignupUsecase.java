package org.gh7035.ieumson.domain.auth.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.auth.controller.dto.ProfileImageResponse;
import org.gh7035.ieumson.domain.auth.controller.dto.SignUpRequest;
import org.gh7035.ieumson.domain.auth.exception.EmailVerificationRequiredException;
import org.gh7035.ieumson.domain.auth.service.MemberAuthCommandService;
import org.gh7035.ieumson.domain.auth.service.MemberAuthGetService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.enums.Role;
import org.gh7035.ieumson.infrastructure.s3.S3FileUploader;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class SignupUsecase {

    private static final String VERIFIED_KEY_PREFIX = "auth:signup:verified:";

    private final MemberAuthGetService memberAuthGetService;
    private final MemberAuthCommandService memberAuthCommandService;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate stringRedisTemplate;
    private final S3FileUploader s3FileUploader;

    @Transactional
    public ProfileImageResponse execute(SignUpRequest request, MultipartFile image) {
        memberAuthGetService.verifyEmailUnused(request.email());
        memberAuthGetService.verifyLoginIdUnused(request.loginId());

        String verifiedKey = VERIFIED_KEY_PREFIX + request.email();
        if (stringRedisTemplate.opsForValue().get(verifiedKey) == null) {
            throw new EmailVerificationRequiredException();
        }

        String profileImageUrl = s3FileUploader.uploadProfileImage(request.loginId(), image);

        try {
            memberAuthCommandService.save(Member.builder()
                    .email(request.email())
                    .name(request.name())
                    .loginId(request.loginId())
                    .password(passwordEncoder.encode(request.password()))
                    .profileImageUrl(profileImageUrl)
                    .emailVerified(true)
                    .role(Role.USER)
                    .build());
        } catch (RuntimeException e) {
            s3FileUploader.deleteIfOwned(profileImageUrl);
            throw e;
        }

        deleteVerifiedKeyAfterCommit(verifiedKey);
        return new ProfileImageResponse(profileImageUrl);
    }

    private void deleteVerifiedKeyAfterCommit(String verifiedKey) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    stringRedisTemplate.delete(verifiedKey);
                }
            });
            return;
        }

        stringRedisTemplate.delete(verifiedKey);
    }
}
