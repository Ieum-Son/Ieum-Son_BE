package org.gh7035.ieumson.domain.progress.service.streak;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.repository.DailyLearningResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StreakGetServiceImpl implements StreakGetService {

    private final DailyLearningResultRepository dailyLearningResultRepository;

    @Override
    public List<DailyLearningResult> findBetween(Member member, LocalDate from, LocalDate to) {
        return dailyLearningResultRepository.findByMemberAndLearnedDateBetween(member, from, to);
    }

    @Override
    public Optional<DailyLearningResult> findLatest(Member member) {
        return dailyLearningResultRepository.findTopByMemberOrderByLearnedDateDesc(member);
    }

    @Override
    public int currentStreak(Member member) {
        DailyLearningResult last = findLatest(member).orElse(null);
        if (last == null) {
            return 0;
        }
        LocalDate today = LocalDate.now(LearningPolicy.ZONE);
        if (last.getLearnedDate().equals(today) || last.getLearnedDate().equals(today.minusDays(1))) {
            return last.getStreakCount();
        }
        return 0;
    }

    @Override
    public boolean recoverable(Member member) {
        return findLatest(member)
                .map(last -> last.getLearnedDate().isBefore(LocalDate.now(LearningPolicy.ZONE).minusDays(1)))
                .orElse(false);
    }
}
