package org.gh7035.ieumson.domain.progress.usecase.util;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.StreakSummaryResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.StreakSummaryResponse.StreakDayResponse;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class StreakResponsesUsecase {

    public StreakSummaryResponse summary(
            Member member,
            int currentStreak,
            boolean recoverable,
            Map<LocalDate, DailyLearningResult> byDate,
            LocalDate from,
            LocalDate today
    ) {
        List<StreakDayResponse> week = new ArrayList<>();
        for (LocalDate date = from; !date.isAfter(today); date = date.plusDays(1)) {
            DailyLearningResult day = byDate.get(date);
            boolean learned = day != null && (day.getWordsCompleted() > 0 || Boolean.TRUE.equals(day.getCompleted()));
            int intensity = day == null ? 0 : LearningPolicy.calendarIntensity(day.getWordsCompleted(), day.getSentencesCompleted());
            week.add(new StreakDayResponse(date, learned, intensity));
        }
        return new StreakSummaryResponse(
                currentStreak,
                member.getNuggetBalance(),
                recoverable,
                LearningPolicy.STREAK_RECOVERY_COST,
                week
        );
    }
}
