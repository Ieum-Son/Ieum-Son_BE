package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class EmailVerificationRequiredException extends BusinessException {
    public EmailVerificationRequiredException() {
        super(AuthErrorCode.EMAIL_VERIFICATION_REQUIRED);
    }
}
