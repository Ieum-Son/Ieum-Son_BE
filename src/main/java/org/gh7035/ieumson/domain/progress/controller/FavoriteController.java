package org.gh7035.ieumson.domain.progress.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.progress.controller.dto.favorite.FavoriteWordListResponse;
import org.gh7035.ieumson.domain.progress.usecase.favorite.AddFavoriteWordUsecase;
import org.gh7035.ieumson.domain.progress.usecase.favorite.GetFavoriteWordsUsecase;
import org.gh7035.ieumson.domain.progress.usecase.favorite.RemoveFavoriteWordUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Favorites", description = "즐겨찾기 API")
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final GetFavoriteWordsUsecase getFavoriteWordsUsecase;
    private final AddFavoriteWordUsecase addFavoriteWordUsecase;
    private final RemoveFavoriteWordUsecase removeFavoriteWordUsecase;

    @Operation(summary = "즐겨찾기 단어 목록", description = "FUNC-007-03")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public FavoriteWordListResponse getFavorites(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return getFavoriteWordsUsecase.execute(userDetails);
    }

    @Operation(summary = "단어 즐겨찾기 추가", description = "마스터한 단어만 즐겨찾기할 수 있다. FUNC-007-03")
    @PostMapping("/{wordId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void addFavorite(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long wordId
    ) {
        addFavoriteWordUsecase.execute(userDetails, wordId);
    }

    @Operation(summary = "단어 즐겨찾기 해제", description = "FUNC-007-03")
    @DeleteMapping("/{wordId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long wordId
    ) {
        removeFavoriteWordUsecase.execute(userDetails, wordId);
    }
}
