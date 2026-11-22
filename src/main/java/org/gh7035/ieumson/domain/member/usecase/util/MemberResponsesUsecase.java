package org.gh7035.ieumson.domain.member.usecase.util;

import org.gh7035.ieumson.domain.member.controller.dto.ProfileResponse;
import org.gh7035.ieumson.domain.member.controller.dto.SettingsResponse;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;
import org.springframework.stereotype.Component;

@Component
public class MemberResponsesUsecase {

    public ProfileResponse profile(Member member, int streakCount) {
        return new ProfileResponse(
                member.getName(),
                member.getEmail(),
                member.getLoginId(),
                member.getProfileImageUrl(),
                member.getNuggetBalance(),
                streakCount
        );
    }

    public SettingsResponse settings(MemberSettings settings) {
        return new SettingsResponse(settings.isDarkMode(), settings.isAlarmEnabled());
    }
}
