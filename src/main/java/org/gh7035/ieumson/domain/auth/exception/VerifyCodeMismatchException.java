package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class VerifyCodeMismatchException extends BusinessException {
    public VerifyCodeMismatchException() {
        super(AuthErrorCode.VERIFY_CODE_MISMATCH);
    }
}
