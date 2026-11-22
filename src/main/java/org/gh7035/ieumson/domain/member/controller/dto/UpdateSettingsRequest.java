package org.gh7035.ieumson.domain.member.controller.dto;

public record UpdateSettingsRequest(
        Boolean darkMode,
        Boolean alarmEnabled
) {
}
