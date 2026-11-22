package org.gh7035.ieumson.domain.member.service;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;

public interface MemberCommandService {

    void changeName(Member member, String name);

    MemberSettings getOrCreateSettings(Member member);

    void updateSettings(MemberSettings settings, Boolean darkMode, Boolean alarmEnabled);
}
