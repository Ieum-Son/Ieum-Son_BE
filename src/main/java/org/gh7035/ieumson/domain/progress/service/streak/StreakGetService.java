package org.gh7035.ieumson.domain.progress.service.streak;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StreakGetService {

    List<DailyLearningResult> findBetween(Member member, LocalDate from, LocalDate to);

    Optional<DailyLearningResult> findLatest(Member member);

    int currentStreak(Member member);

    boolean recoverable(Member member);
}
