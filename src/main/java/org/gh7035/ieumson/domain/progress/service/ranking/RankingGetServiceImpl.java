package org.gh7035.ieumson.domain.progress.service.ranking;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.repository.MemberRepository;
import org.gh7035.ieumson.domain.progress.model.GoldTransaction;
import org.gh7035.ieumson.domain.progress.repository.GoldTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RankingGetServiceImpl implements RankingGetService {

    private final MemberRepository memberRepository;
    private final GoldTransactionRepository goldTransactionRepository;

    @Override
    public Page<Member> findRankedMembers(Pageable pageable) {
        return memberRepository.findAllByOrderByNuggetBalanceDescIdAsc(pageable);
    }

    @Override
    public long countWithMoreGold(int nuggetBalance) {
        return memberRepository.countByNuggetBalanceGreaterThan(nuggetBalance);
    }

    @Override
    public Page<GoldTransaction> findGoldHistory(Member member, Pageable pageable) {
        return goldTransactionRepository.findByMemberOrderByCreatedAtDesc(member, pageable);
    }
}
