package org.gh7035.ieumson.domain.progress.usecase.streak;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.StreakSummaryResponse;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.service.streak.StreakGetService;
import org.gh7035.ieumson.domain.progress.usecase.util.StreakResponsesUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetStreakSummaryUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final StreakGetService streakGetService;
    private final StreakResponsesUsecase streakResponsesUsecase;

    @Transactional(readOnly = true)
    public StreakSummaryResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        LocalDate today = LocalDate.now(LearningPolicy.ZONE);
        LocalDate from = today.minusDays(6);
        Map<LocalDate, DailyLearningResult> byDate = streakGetService.findBetween(member, from, today).stream()
                .collect(Collectors.toMap(DailyLearningResult::getLearnedDate, Function.identity()));
        return streakResponsesUsecase.summary(
                member,
                streakGetService.currentStreak(member),
                streakGetService.recoverable(member),
                byDate,
                from,
                today
        );
    }
}
