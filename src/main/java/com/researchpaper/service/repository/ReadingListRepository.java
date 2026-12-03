package com.researchpaper.service.repository;

import com.researchpaper.service.entity.ReadingListEntry;
import com.researchpaper.service.entity.ReadingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReadingListRepository extends JpaRepository<ReadingListEntry, Long> {

    boolean existsByUsernameAndPaperId(String username, Long paperId);

    Optional<ReadingListEntry> findByUsernameAndPaperId(String username, Long paperId);

    List<ReadingListEntry> findByUsernameOrderByAddedAtDesc(String username);

    List<ReadingListEntry> findByUsernameAndStatusOrderByAddedAtDesc(String username, ReadingStatus status);
}