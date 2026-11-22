package org.gh7035.ieumson.domain.progress.usecase.learning;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.WordLearning;
import org.gh7035.ieumson.domain.progress.service.learning.LearningCommandService;
import org.gh7035.ieumson.domain.progress.service.learning.LearningGetService;
import org.gh7035.ieumson.domain.progress.usecase.util.TodayLearningResponsesUsecase;
import org.gh7035.ieumson.domain.study.model.Sentence;
import org.gh7035.ieumson.domain.study.model.Word;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class GetTodayLearningUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final LearningCommandService learningCommandService;
    private final LearningGetService learningGetService;
    private final TodayLearningResponsesUsecase todayLearningResponsesUsecase;

    @Transactional
    public TodayLearningResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        DailyLearningResult today = learningCommandService.getOrCreate(member);

        List<Long> wordIds = Stream.concat(today.assignedWordIds().stream(), today.assignedReviewWordIds().stream())
                .distinct()
                .toList();
        Map<Long, Word> words = learningGetService.findWords(wordIds);
        Map<Long, WordLearning> learnings = learningGetService.findLearnings(member, words.keySet());
        Map<Long, Sentence> sentences = learningGetService.findSentences(today.assignedSentenceIds());

        return todayLearningResponsesUsecase.of(
                today,
                words,
                learnings,
                sentences,
                learningGetService.findOptionWords(sentences.values().stream().toList())
        );
    }
}
