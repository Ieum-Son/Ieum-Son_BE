package org.gh7035.ieumson.domain.progress.service.favorite;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.WordFavorite;
import org.gh7035.ieumson.domain.progress.repository.WordFavoriteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteGetServiceImpl implements FavoriteGetService {

    private final WordFavoriteRepository wordFavoriteRepository;

    @Override
    public List<WordFavorite> findByMember(Member member) {
        return wordFavoriteRepository.findByMemberOrderByCreatedAtDesc(member);
    }
}
