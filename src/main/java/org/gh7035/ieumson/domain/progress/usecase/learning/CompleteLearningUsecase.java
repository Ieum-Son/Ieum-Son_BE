package org.gh7035.ieumson.domain.progress.usecase.learning;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.progress.service.learning.LearningCommandService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.GoldTransaction;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.model.enums.GoldTransactionType;
import org.gh7035.ieumson.domain.progress.repository.GoldTransactionRepository;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.CompleteLearningResponse;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class CompleteLearningUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final LearningCommandService todaySessionService;
    private final GoldTransactionRepository goldTransactionRepository;

    public CompleteLearningResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        DailyLearningResult today = todaySessionService.getOrCreate(member);

        if (!today.isReadyToComplete()) {
            throw new BusinessException(GlobalErrorCode.LEARNING_NOT_COMPLETED);
        }

        int goldFromWords = today.getWordsCompleted() * LearningPolicy.GOLD_PER_WORD;
        int streakBonus = 0;
        if (Boolean.TRUE.equals(today.getGoldAwarded())) {
            return new CompleteLearningResponse(
                    today.getStreakCount(),
                    0,
                    goldFromWords,
                    0,
                    member.getNuggetBalance(),
                    today.getWordsCompleted(),
                    today.getSentencesCompleted()
            );
        }

        if (goldFromWords > 0) {
            member.addGold(goldFromWords);
            goldTransactionRepository.save(GoldTransaction.of(
                    member,
                    GoldTransactionType.EARN_LEARNING,
                    goldFromWords,
                    today.getLearnedDate().getMonthValue() + "/" + today.getLearnedDate().getDayOfMonth() + " 학습 완료"
            ));
        }

        if (today.getStreakCount() >= 2) {
            streakBonus = LearningPolicy.randomStreakBonus();
            member.addGold(streakBonus);
            goldTransactionRepository.save(GoldTransaction.of(
                    member,
                    GoldTransactionType.EARN_STREAK_BONUS,
                    streakBonus,
                    "연속 학습 보너스"
            ));
        }

        today.markCompleted();
        today.markGoldAwarded();

        return new CompleteLearningResponse(
                today.getStreakCount(),
                goldFromWords + streakBonus,
                goldFromWords,
                streakBonus,
                member.getNuggetBalance(),
                today.getWordsCompleted(),
                today.getSentencesCompleted()
        );
    }
}
