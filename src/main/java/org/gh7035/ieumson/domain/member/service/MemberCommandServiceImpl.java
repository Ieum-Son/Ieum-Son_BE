package org.gh7035.ieumson.domain.member.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.model.MemberSettings;
import org.gh7035.ieumson.domain.member.repository.MemberSettingsRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberCommandServiceImpl implements MemberCommandService {

    private final MemberSettingsRepository memberSettingsRepository;

    @Override
    public void changeName(Member member, String name) {
        member.changeName(name);
    }

    @Override
    public MemberSettings getOrCreateSettings(Member member) {
        return memberSettingsRepository.findByMember(member)
                .orElseGet(() -> memberSettingsRepository.save(MemberSettings.of(member)));
    }

    @Override
    public void updateSettings(MemberSettings settings, Boolean darkMode, Boolean alarmEnabled) {
        settings.update(darkMode, alarmEnabled);
    }
}
