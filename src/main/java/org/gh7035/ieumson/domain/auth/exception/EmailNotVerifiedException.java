package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class EmailNotVerifiedException extends BusinessException {
    public EmailNotVerifiedException() {
        super(AuthErrorCode.EMAIL_NOT_VERIFIED);
    }
}
