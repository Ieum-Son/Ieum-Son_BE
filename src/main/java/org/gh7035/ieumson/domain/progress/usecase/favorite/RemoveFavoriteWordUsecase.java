package org.gh7035.ieumson.domain.progress.usecase.favorite;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.model.WordFavorite;
import org.gh7035.ieumson.domain.progress.repository.WordFavoriteRepository;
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
public class RemoveFavoriteWordUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final WordRepository wordRepository;
    private final WordFavoriteRepository wordFavoriteRepository;

    public void execute(CustomUserDetails userDetails, Long wordId) {
        Member member = currentMemberFinder.get(userDetails);
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.WORD_NOT_FOUND));
        WordFavorite favorite = wordFavoriteRepository.findByMemberAndWord(member, word)
                .orElseThrow(() -> new BusinessException(GlobalErrorCode.FAVORITE_NOT_FOUND));
        wordFavoriteRepository.delete(favorite);
    }
}
