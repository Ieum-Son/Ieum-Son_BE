package org.gh7035.ieumson.domain.progress.controller.dto.streak;

public record RecoverStreakResponse(
        int streakCount,
        int goldBalance,
        int spentGold
) {
}
