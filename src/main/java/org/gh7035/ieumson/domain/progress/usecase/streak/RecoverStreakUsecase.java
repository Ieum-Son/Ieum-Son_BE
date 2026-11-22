package org.gh7035.ieumson.domain.progress.usecase.streak;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.progress.service.learning.LearningCommandService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.GoldTransaction;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.model.enums.GoldTransactionType;
import org.gh7035.ieumson.domain.progress.repository.DailyLearningResultRepository;
import org.gh7035.ieumson.domain.progress.repository.GoldTransactionRepository;
import org.gh7035.ieumson.domain.progress.controller.dto.streak.RecoverStreakResponse;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Transactional
public class RecoverStreakUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final LearningCommandService todaySessionService;
    private final DailyLearningResultRepository dailyLearningResultRepository;
    private final GoldTransactionRepository goldTransactionRepository;

    public RecoverStreakResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        LocalDate today = LocalDate.now(LearningPolicy.ZONE);
        DailyLearningResult previous = dailyLearningResultRepository
                .findTopByMemberAndLearnedDateBeforeOrderByLearnedDateDesc(member, today)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.STREAK_NOT_BROKEN));

        if (previous.getLearnedDate().equals(today.minusDays(1))) {
            throw new BusinessException(GlobalErrorCode.STREAK_NOT_BROKEN);
        }
        if (member.getNuggetBalance() < LearningPolicy.STREAK_RECOVERY_COST) {
            throw new BusinessException(GlobalErrorCode.INSUFFICIENT_GOLD);
        }

        member.deductGold(LearningPolicy.STREAK_RECOVERY_COST);
        goldTransactionRepository.save(GoldTransaction.of(
                member,
                GoldTransactionType.SPEND_STREAK_RECOVERY,
                LearningPolicy.STREAK_RECOVERY_COST,
                "스트릭 회복"
        ));

        DailyLearningResult todayResult = todaySessionService.getOrCreate(member);
        todayResult.restoreStreak(previous.getStreakCount() + 1);

        return new RecoverStreakResponse(
                todayResult.getStreakCount(),
                member.getNuggetBalance(),
                LearningPolicy.STREAK_RECOVERY_COST
        );
    }
}
