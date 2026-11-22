package org.gh7035.ieumson.domain.progress.usecase.streak;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.CalendarStreakResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.CalendarStreakResponse.CalendarDayResponse;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.service.streak.StreakGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetCalendarStreakUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final StreakGetService streakGetService;

    @Transactional(readOnly = true)
    public CalendarStreakResponse execute(CustomUserDetails userDetails, Integer year, Integer month) {
        Member member = currentMemberFinder.get(userDetails);
        LocalDate today = LocalDate.now(LearningPolicy.ZONE);
        YearMonth yearMonth = (year == null || month == null)
                ? YearMonth.from(today)
                : YearMonth.of(year, month);

        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();
        Map<LocalDate, DailyLearningResult> byDate = streakGetService.findBetween(member, from, to).stream()
                .collect(Collectors.toMap(DailyLearningResult::getLearnedDate, Function.identity()));

        List<CalendarDayResponse> days = from.datesUntil(to.plusDays(1))
                .map(date -> {
                    DailyLearningResult day = byDate.get(date);
                    int words = day == null ? 0 : day.getWordsCompleted();
                    int sentences = day == null ? 0 : day.getSentencesCompleted();
                    return new CalendarDayResponse(
                            date,
                            words,
                            sentences,
                            LearningPolicy.calendarIntensity(words, sentences)
                    );
                })
                .toList();

        return new CalendarStreakResponse(
                yearMonth.getYear(),
                yearMonth.getMonthValue(),
                streakGetService.currentStreak(member),
                days
        );
    }
}
