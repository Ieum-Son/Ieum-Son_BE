package org.gh7035.ieumson.domain.progress.usecase.favorite;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.favorite.FavoriteWordListResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.favorite.FavoriteWordListResponse.FavoriteWordResponse;
import org.gh7035.ieumson.domain.progress.model.WordFavorite;
import org.gh7035.ieumson.domain.progress.service.favorite.FavoriteGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetFavoriteWordsUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final FavoriteGetService favoriteGetService;

    @Transactional(readOnly = true)
    public FavoriteWordListResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        return new FavoriteWordListResponse(
                favoriteGetService.findByMember(member).stream()
                        .map(WordFavorite::getWord)
                        .map(word -> new FavoriteWordResponse(
                                word.getId(),
                                word.getWord(),
                                word.getDefinition(),
                                word.getVideoLink(),
                                word.getCategory()
                        ))
                        .toList()
        );
    }
}
