package org.gh7035.ieumson.domain.member.controller.dto;

public record SettingsResponse(
        boolean darkMode,
        boolean alarmEnabled
) {
}
