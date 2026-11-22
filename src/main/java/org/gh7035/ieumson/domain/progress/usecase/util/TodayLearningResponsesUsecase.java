package org.gh7035.ieumson.domain.progress.usecase.util;

import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.LearningStep;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.SentenceOptionResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.TodayProgressResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.TodayReviewResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.TodaySentenceResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.learning.TodayLearningResponse.TodayWordResponse;
import org.gh7035.ieumson.domain.progress.model.DailyLearningResult;
import org.gh7035.ieumson.domain.progress.model.LearningPolicy;
import org.gh7035.ieumson.domain.progress.model.WordLearning;
import org.gh7035.ieumson.domain.study.model.Sentence;
import org.gh7035.ieumson.domain.study.model.Word;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class TodayLearningResponsesUsecase {

    public TodayLearningResponse of(
            DailyLearningResult today,
            Map<Long, Word> words,
            Map<Long, WordLearning> learnings,
            Map<Long, Sentence> sentences,
            Map<Long, Word> optionWords
    ) {
        List<TodayWordResponse> wordResponses = today.assignedWordIds().stream()
                .map(words::get)
                .filter(Objects::nonNull)
                .map(word -> toWordResponse(word, learnings.get(word.getId())))
                .toList();
        List<TodaySentenceResponse> sentenceResponses = today.assignedSentenceIds().stream()
                .map(sentences::get)
                .filter(Objects::nonNull)
                .map(sentence -> toSentenceResponse(sentence, today.isSentenceCompleted(sentence.getId()), optionWords))
                .toList();
        List<TodayReviewResponse> reviewResponses = today.assignedReviewWordIds().stream()
                .map(words::get)
                .filter(Objects::nonNull)
                .map(word -> toReviewResponse(word, learnings.get(word.getId()), today.isReviewCompleted(word.getId())))
                .toList();

        TodayProgressResponse progress = new TodayProgressResponse(
                today.getWordsCompleted(),
                wordResponses.size(),
                today.getSentencesCompleted(),
                sentenceResponses.size(),
                today.completedReviewWordIds().size(),
                reviewResponses.size()
        );

        return new TodayLearningResponse(
                today.getLearnedDate(),
                today.getStreakCount(),
                Boolean.TRUE.equals(today.getCompleted()),
                Boolean.TRUE.equals(today.getGoldAwarded()),
                resolveStep(today, wordResponses),
                wordResponses,
                sentenceResponses,
                reviewResponses,
                progress
        );
    }

    private LearningStep resolveStep(DailyLearningResult today, List<TodayWordResponse> words) {
        if (Boolean.TRUE.equals(today.getCompleted())) {
            return LearningStep.DONE;
        }
        boolean wordsDone = words.stream().allMatch(TodayWordResponse::isMastered);
        if (!wordsDone) {
            return LearningStep.WORD;
        }
        if (!today.completedSentenceIds().containsAll(today.assignedSentenceIds())) {
            return LearningStep.SENTENCE;
        }
        if (!today.completedReviewWordIds().containsAll(today.assignedReviewWordIds())) {
            return LearningStep.REVIEW;
        }
        return LearningStep.COMPLETE;
    }

    private TodayWordResponse toWordResponse(Word word, WordLearning learning) {
        return new TodayWordResponse(
                word.getId(),
                word.getWord(),
                word.getDefinition(),
                word.getVideoLink(),
                word.getCategory(),
                word.getDifficulty(),
                learning == null ? 0f : learning.getBestAccuracy(),
                learning == null ? 0 : learning.getAttemptCount(),
                learning != null && Boolean.TRUE.equals(learning.getIsMastered())
        );
    }

    private TodaySentenceResponse toSentenceResponse(Sentence sentence, boolean completed, Map<Long, Word> optionWords) {
        List<SentenceOptionResponse> options = sentence.getOptions().stream()
                .map(optionWords::get)
                .filter(Objects::nonNull)
                .map(word -> new SentenceOptionResponse(word.getId(), word.getWord(), word.getVideoLink()))
                .toList();
        return new TodaySentenceResponse(sentence.getId(), sentence.getSentenceKor(), completed, options);
    }

    private TodayReviewResponse toReviewResponse(Word word, WordLearning learning, boolean completed) {
        LocalDateTime lastPracticedAt = learning == null ? null : learning.getLastPracticedAt();
        long elapsedHours = lastPracticedAt == null
                ? 0
                : Duration.between(lastPracticedAt, LocalDateTime.now()).toHours();
        return new TodayReviewResponse(
                word.getId(),
                word.getWord(),
                word.getDefinition(),
                word.getVideoLink(),
                lastPracticedAt,
                elapsedHours,
                LearningPolicy.REVIEW_TIME_LIMIT_SECONDS,
                completed
        );
    }
}
