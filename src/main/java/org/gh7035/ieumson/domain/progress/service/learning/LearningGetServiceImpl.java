package org.gh7035.ieumson.domain.progress.service.learning;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.WordLearning;
import org.gh7035.ieumson.domain.progress.repository.WordLearningRepository;
import org.gh7035.ieumson.domain.study.model.Sentence;
import org.gh7035.ieumson.domain.study.model.Word;
import org.gh7035.ieumson.domain.study.repository.SentenceRepository;
import org.gh7035.ieumson.domain.study.repository.WordRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningGetServiceImpl implements LearningGetService {

    private final WordRepository wordRepository;
    private final SentenceRepository sentenceRepository;
    private final WordLearningRepository wordLearningRepository;

    @Override
    public Set<Long> findMasteredWordIds(Member member) {
        return wordLearningRepository.findByMemberAndIsMasteredTrue(member).stream()
                .map(WordLearning::getWord)
                .map(Word::getId)
                .collect(Collectors.toSet());
    }

    @Override
    public Map<Long, Word> findWords(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return wordRepository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(Word::getId, Function.identity()));
    }

    @Override
    public Map<Long, Sentence> findSentences(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return sentenceRepository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(Sentence::getId, Function.identity()));
    }

    @Override
    public Map<Long, WordLearning> findLearnings(Member member, Collection<Long> wordIds) {
        if (wordIds == null || wordIds.isEmpty()) {
            return Map.of();
        }
        return wordLearningRepository.findByMemberAndWordIdIn(member, wordIds).stream()
                .collect(Collectors.toMap(learning -> learning.getWord().getId(), Function.identity()));
    }

    @Override
    public Map<Long, Word> findOptionWords(List<Sentence> sentences) {
        List<Long> optionIds = sentences.stream()
                .flatMap(sentence -> sentence.getOptions().stream())
                .distinct()
                .toList();
        return findWords(optionIds);
    }
}
