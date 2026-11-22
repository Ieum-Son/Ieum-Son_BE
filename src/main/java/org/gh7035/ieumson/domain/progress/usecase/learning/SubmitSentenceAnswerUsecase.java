package org.gh7035.ieumson.domain.progress.usecase.learning;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.progress.service.learning.LearningCommandService;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.SubmitSentenceAnswerRequest;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.SentenceAnswerResponse;
import org.gh7035.ieumson.domain.study.model.Sentence;
import org.gh7035.ieumson.domain.study.repository.SentenceRepository;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class SubmitSentenceAnswerUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final LearningCommandService todaySessionService;
    private final SentenceRepository sentenceRepository;

    public SentenceAnswerResponse execute(CustomUserDetails userDetails, Long sentenceId, SubmitSentenceAnswerRequest request) {
        Member member = currentMemberFinder.get(userDetails);
        DailyLearningResult today = todaySessionService.getOrCreate(member);
        Sentence sentence = sentenceRepository.findById(sentenceId)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.SENTENCE_NOT_FOUND));

        if (!today.hasAssignedSentence(sentenceId)) {
            throw new BusinessException(GlobalErrorCode.SENTENCE_NOT_IN_TODAY_SESSION);
        }

        Long answerWordId = sentence.getBlankWord().getId();
        boolean correct = answerWordId.equals(request.selectedWordId());
        if (correct && !today.isSentenceCompleted(sentenceId)) {
            today.completeSentence(sentenceId);
        }

        return new SentenceAnswerResponse(
                sentenceId,
                correct,
                answerWordId,
                today.isSentenceCompleted(sentenceId)
        );
    }
}
