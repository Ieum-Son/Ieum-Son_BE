package org.gh7035.ieumson.domain.study.usecase;

import lombok.RequiredArgsConstructor;
import org.gh7035.ieumson.domain.member.model.Member;
import org.gh7035.ieumson.domain.member.service.CurrentMemberFinder;
import org.gh7035.ieumson.domain.progress.service.learning.LearningGetService;
import org.gh7035.ieumson.domain.study.controller.dto.CurriculumResponse;
import org.gh7035.ieumson.domain.study.service.CurriculumGetService;
import org.gh7035.ieumson.domain.study.usecase.util.CurriculumResponsesUsecase;
import org.gh7035.ieumson.global.security.auth.CustomUserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetCurriculumUsecase {

    private final CurrentMemberFinder currentMemberFinder;
    private final CurriculumGetService curriculumGetService;
    private final LearningGetService learningGetService;
    private final CurriculumResponsesUsecase curriculumResponsesUsecase;

    @Transactional(readOnly = true)
    public CurriculumResponse execute(CustomUserDetails userDetails) {
        Member member = currentMemberFinder.get(userDetails);
        return curriculumResponsesUsecase.of(
                curriculumGetService.findChapters(),
                curriculumGetService.findLessons(),
                curriculumGetService.findWords(),
                learningGetService.findMasteredWordIds(member)
        );
    }
}
