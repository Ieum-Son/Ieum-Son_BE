package org.gh7035.ieumson.domain.progress.service.ranking;

import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.progress.model.GoldTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RankingGetService {

    Page<Member> findRankedMembers(Pageable pageable);

    long countWithMoreGold(int nuggetBalance);

    Page<GoldTransaction> findGoldHistory(Member member, Pageable pageable);
}
