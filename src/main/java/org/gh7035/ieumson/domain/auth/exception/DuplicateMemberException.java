package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class DuplicateMemberException extends BusinessException {
    public DuplicateMemberException(Throwable cause) {
        super(AuthErrorCode.DUPLICATE_ENTRY, cause);
    }
}
