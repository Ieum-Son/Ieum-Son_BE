package org.gh7035.ieumson.domain.progress.service.favorite;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.WordFavorite;

import java.util.List;

public interface FavoriteGetService {

    List<WordFavorite> findByMember(Member member);
}
