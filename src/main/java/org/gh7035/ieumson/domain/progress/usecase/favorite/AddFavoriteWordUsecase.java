package org.gh7035.ieumson.domain.progress.usecase.favorite;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.model.WordFavorite;
import org.gh7035.ieumson.domain.progress.model.WordLearning;
import org.gh7035.ieumson.domain.progress.repository.WordFavoriteRepository;
import org.gh7035.ieumson.domain.progress.repository.WordLearningRepository;
import org.gh7035.ieumson.domain.study.model.Word;
import org.gh7035.ieumson.domain.study.repository.WordRepository;
import org.gh7035.ieumson.global.exception.GlobalErrorCode;
import org.gh7035.ieumson.global.exception.BusinessException;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class AddFavoriteWordUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final WordRepository wordRepository;
    private final WordLearningRepository wordLearningRepository;
    private final WordFavoriteRepository wordFavoriteRepository;

    public void execute(CustomUserDetails userDetails, Long wordId) {
        Member member = currentMemberFinder.get(userDetails);
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.WORD_NOT_FOUND));

        WordLearning learning = wordLearningRepository.findByMemberAndWord(member, word)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.WORD_NOT_MASTERED));
        if (!Boolean.TRUE.equals(learning.getIsMastered())) {
            throw new BusinessException(GlobalErrorCode.WORD_NOT_MASTERED);
        }
        if (wordFavoriteRepository.existsByMemberAndWord(member, word)) {
            throw new BusinessException(GlobalErrorCode.FAVORITE_ALREADY_EXISTS);
        }

        wordFavoriteRepository.save(WordFavorite.of(member, word));
    }
}
