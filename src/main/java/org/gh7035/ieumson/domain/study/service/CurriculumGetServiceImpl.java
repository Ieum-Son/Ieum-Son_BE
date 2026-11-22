package org.gh7035.ieumson.domain.study.service;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.study.model.Chapter;
import org.gh7035.ieumson.domain.study.model.Lesson;
import org.gh7035.ieumson.domain.study.model.Word;
import org.gh7035.ieumson.domain.study.repository.ChapterRepository;
import org.gh7035.ieumson.domain.study.repository.LessonRepository;
import org.gh7035.ieumson.domain.study.repository.WordRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CurriculumGetServiceImpl implements CurriculumGetService {

    private final ChapterRepository chapterRepository;
    private final LessonRepository lessonRepository;
    private final WordRepository wordRepository;

    @Override
    public List<Chapter> findChapters() {
        return chapterRepository.findAllByOrderByOrderNumberAsc();
    }

    @Override
    public List<Lesson> findLessons() {
        return lessonRepository.findAll();
    }

    @Override
    public List<Word> findWords() {
        return wordRepository.findAll();
    }
}
