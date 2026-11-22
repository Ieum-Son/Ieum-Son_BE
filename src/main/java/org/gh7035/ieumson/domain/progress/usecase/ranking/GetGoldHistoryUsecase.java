package org.gh7035.ieumson.domain.progress.usecase.ranking;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.controller.dto.ranking.GoldHistoryResponse;
import org.gh7035.ieumson.domain.progress.controller.dto.ranking.GoldHistoryResponse.GoldTransactionResponse;
import org.gh7035.ieumson.domain.progress.model.GoldTransaction;
import org.gh7035.ieumson.domain.progress.service.ranking.RankingGetService;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetGoldHistoryUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final RankingGetService rankingGetService;

    @Transactional(readOnly = true)
    public GoldHistoryResponse execute(CustomUserDetails userDetails, Pageable pageable) {
        Member member = currentMemberFinder.get(userDetails);
        Page<GoldTransaction> page = rankingGetService.findGoldHistory(member, pageable);
        return new GoldHistoryResponse(
                member.getNuggetBalance(),
                page.getContent().stream()
                        .map(tx -> new GoldTransactionResponse(
                                tx.getId(),
                                tx.getAmount(),
                                tx.getType(),
                                tx.getDescription(),
                                tx.getCreatedAt()
                        ))
                        .toList()
        );
    }
}
