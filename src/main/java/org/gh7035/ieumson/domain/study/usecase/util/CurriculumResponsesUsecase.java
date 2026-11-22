package org.gh7035.ieumson.domain.study.usecase.util;

import org.gh7035.ieumson.domain.study.controller.dto.CurriculumResponse;
import org.gh7035.ieumson.domain.study.controller.dto.CurriculumResponse.ChapterResponse;
import org.gh7035.ieumson.domain.study.controller.dto.CurriculumResponse.LessonResponse;
import org.gh7035.ieumson.domain.study.model.Chapter;
import org.gh7035.ieumson.domain.study.model.Lesson;
import org.gh7035.ieumson.domain.study.model.Word;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CurriculumResponsesUsecase {

    public CurriculumResponse of(
            List<Chapter> chapters,
            List<Lesson> lessons,
            List<Word> words,
            Set<Long> masteredWordIds
    ) {
        Map<Long, List<Lesson>> lessonsByChapter = lessons.stream()
                .collect(Collectors.groupingBy(lesson -> lesson.getChapter().getId()));
        Map<Long, List<Word>> wordsByLesson = words.stream()
                .collect(Collectors.groupingBy(word -> word.getLesson().getId()));

        Long currentChapterId = resolveCurrentChapterId(chapters, lessonsByChapter, wordsByLesson, masteredWordIds);

        List<ChapterResponse> chapterResponses = chapters.stream()
                .map(chapter -> {
                    List<LessonResponse> lessonResponses = lessonsByChapter
                            .getOrDefault(chapter.getId(), List.of())
                            .stream()
                            .sorted((a, b) -> Integer.compare(a.getOrderNumber(), b.getOrderNumber()))
                            .map(lesson -> toLesson(lesson, wordsByLesson.getOrDefault(lesson.getId(), List.of()), masteredWordIds))
                            .toList();
                    return new ChapterResponse(
                            chapter.getId(),
                            chapter.getTitle(),
                            chapter.getDescription(),
                            chapter.getOrderNumber(),
                            chapter.getId().equals(currentChapterId),
                            lessonResponses
                    );
                })
                .toList();

        return new CurriculumResponse(currentChapterId, chapterResponses);
    }

    private LessonResponse toLesson(Lesson lesson, List<Word> lessonWords, Set<Long> masteredWordIds) {
        int mastered = (int) lessonWords.stream()
                .filter(word -> masteredWordIds.contains(word.getId()))
                .count();
        return new LessonResponse(
                lesson.getId(),
                lesson.getName(),
                lesson.getDescription(),
                lesson.getOrderNumber(),
                lessonWords.size(),
                mastered
        );
    }

    private Long resolveCurrentChapterId(
            List<Chapter> chapters,
            Map<Long, List<Lesson>> lessonsByChapter,
            Map<Long, List<Word>> wordsByLesson,
            Set<Long> masteredWordIds
    ) {
        for (Chapter chapter : chapters) {
            boolean allMastered = lessonsByChapter.getOrDefault(chapter.getId(), List.of()).stream()
                    .flatMap(lesson -> wordsByLesson.getOrDefault(lesson.getId(), List.of()).stream())
                    .allMatch(word -> masteredWordIds.contains(word.getId()));
            boolean hasWords = lessonsByChapter.getOrDefault(chapter.getId(), List.of()).stream()
                    .anyMatch(lesson -> !wordsByLesson.getOrDefault(lesson.getId(), List.of()).isEmpty());
            if (hasWords && !allMastered) {
                return chapter.getId();
            }
        }
        return chapters.isEmpty() ? null : chapters.getLast().getId();
    }
}
