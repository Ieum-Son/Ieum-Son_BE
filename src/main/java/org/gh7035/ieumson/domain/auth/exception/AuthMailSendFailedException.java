package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class AuthMailSendFailedException extends BusinessException {
    public AuthMailSendFailedException(Throwable cause) {
        super(AuthErrorCode.AUTH_MAIL_SEND_FAILED, cause);
    }
}
