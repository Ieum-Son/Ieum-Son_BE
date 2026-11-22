package org.gh7035.ieumson.domain.study.repository;

import org.gh7035.ieumson.domain.study.model.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findAllByOrderByOrderNumberAsc();
}
