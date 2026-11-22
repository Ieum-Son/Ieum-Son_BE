package org.gh7035.ieumson.domain.study.service;

import org.gh7035.ieumson.domain.study.model.Chapter;
import org.gh7035.ieumson.domain.study.model.Lesson;
import org.gh7035.ieumson.domain.study.model.Word;

import java.util.List;

public interface CurriculumGetService {

    List<Chapter> findChapters();

    List<Lesson> findLessons();

    List<Word> findWords();
}
