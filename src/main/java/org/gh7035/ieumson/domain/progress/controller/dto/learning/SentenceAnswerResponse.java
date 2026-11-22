package org.gh7035.ieumson.domain.progress.controller.dto.learning;

public record SentenceAnswerResponse(
        Long sentenceId,
        boolean correct,
        Long answerWordId,
        boolean isCompleted
) {
}
