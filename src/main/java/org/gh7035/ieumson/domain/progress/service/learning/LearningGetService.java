package org.gh7035.ieumson.domain.progress.service.learning;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.WordLearning;
import org.gh7035.ieumson.domain.study.model.Sentence;
import org.gh7035.ieumson.domain.study.model.Word;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface LearningGetService {

    Set<Long> findMasteredWordIds(Member member);

    Map<Long, Word> findWords(Collection<Long> ids);

    Map<Long, Sentence> findSentences(Collection<Long> ids);

    Map<Long, WordLearning> findLearnings(Member member, Collection<Long> wordIds);

    Map<Long, Word> findOptionWords(List<Sentence> sentences);
}
