package org.gh7035.ieumson.domain.progress.usecase.ranking;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.ranking.RankingResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.ranking.RankingResponse.RankingItemResponse;
import org.gh7035.ieumson.domain.progress.service.ranking.RankingGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetRankingUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final RankingGetService rankingGetService;

    @Transactional(readOnly = true)
    public RankingResponse execute(CustomUserDetails userDetails, Pageable pageable) {
        Member me = currentMemberFinder.get(userDetails);
        Page<Member> page = rankingGetService.findRankedMembers(pageable);
        int myRank = (int) rankingGetService.countWithMoreGold(me.getNuggetBalance()) + 1;

        int startRank = (int) pageable.getOffset() + 1;
        List<RankingItemResponse> items = new ArrayList<>();
        int rank = startRank;
        for (Member member : page.getContent()) {
            items.add(new RankingItemResponse(
                    rank++,
                    member.getName(),
                    member.getProfileImageUrl(),
                    member.getNuggetBalance(),
                    member.getId().equals(me.getId())
            ));
        }
        return new RankingResponse(myRank, me.getNuggetBalance(), page.getTotalElements(), items);
    }
}
