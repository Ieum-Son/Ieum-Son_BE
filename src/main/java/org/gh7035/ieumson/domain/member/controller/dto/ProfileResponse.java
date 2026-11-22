package org.gh7035.ieumson.domain.member.controller.dto;

public record ProfileResponse(
        String name,
        String email,
        String loginId,
        String profileImageUrl,
        int gold,
        int streakCount
) {
}
