package org.gh7035.ieumson.domain.member.service;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;

public interface MemberGetService {

    Member get(CustomUserDetails userDetails);

    MemberSettings findSettings(Member member);
}
