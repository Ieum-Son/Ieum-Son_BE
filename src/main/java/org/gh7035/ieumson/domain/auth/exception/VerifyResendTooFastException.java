package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class VerifyResendTooFastException extends BusinessException {
    public VerifyResendTooFastException() {
        super(AuthErrorCode.VERIFY_EMAIL_RESEND_TOO_FAST);
    }
}
