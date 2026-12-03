package com.researchpaper.service.repository;

import com.researchpaper.service.entity.ResearchPaper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResearchPaperRepository extends JpaRepository<ResearchPaper, Long> {

    @Query("SELECT p FROM ResearchPaper p WHERE " +
           "(:year IS NULL OR p.publicationYear = :year) AND " +
           "LOWER(COALESCE(p.authors, '')) LIKE LOWER(CONCAT('%', :author, '%'))")
    Page<ResearchPaper> filterPapers(@Param("year") Integer year,
                                     @Param("author") String author,
                                     Pageable pageable);

    @Query(value = "SELECT * FROM research_papers p " +
                   "WHERE to_tsvector('english', COALESCE(p.title, '') || ' ' || COALESCE(p.abstract_text, '')) " +
                   "@@ plainto_tsquery('english', :query) " +
                   "ORDER BY ts_rank(to_tsvector('english', COALESCE(p.title, '') || ' ' || COALESCE(p.abstract_text, '')), " +
                   "plainto_tsquery('english', :query)) DESC",
           countQuery = "SELECT COUNT(*) FROM research_papers p " +
                        "WHERE to_tsvector('english', COALESCE(p.title, '') || ' ' || COALESCE(p.abstract_text, '')) " +
                        "@@ plainto_tsquery('english', :query)",
           nativeQuery = true)
    Page<ResearchPaper> searchPapers(@Param("query") String query, Pageable pageable);

    @Query("SELECT c FROM ResearchPaper s JOIN s.citedPapers c WHERE s.id = :id")
    List<ResearchPaper> findPapersCitedBy(@Param("id") Long id);

    @Query("SELECT s FROM ResearchPaper s JOIN s.citedPapers c WHERE c.id = :id")
    List<ResearchPaper> findPapersCiting(@Param("id") Long id);
}