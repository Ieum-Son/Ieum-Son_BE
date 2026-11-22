package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class VerifyCodeExpiredException extends BusinessException {
    public VerifyCodeExpiredException() {
        super(AuthErrorCode.VERIFY_CODE_EXPIRED);
    }
}
