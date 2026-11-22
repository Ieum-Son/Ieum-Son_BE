package org.gh7035.ieumson.domain.auth.service;

import org.gh7035.ieumson.domain.member.model.Member;

public interface MemberAuthGetService {

    Member getByLoginIdForLogin(String loginId);

    Member getById(Long id);

    void verifyEmailUnused(String email);

    void verifyLoginIdUnused(String loginId);
}
