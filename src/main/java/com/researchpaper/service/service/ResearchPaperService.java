package com.researchpaper.service.service;

import com.researchpaper.service.entity.ResearchPaper;
import com.researchpaper.service.exception.ResourceNotFoundException;
import com.researchpaper.service.repository.ResearchPaperRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResearchPaperService {

    private final ResearchPaperRepository researchPaperRepository;

    public ResearchPaperService(ResearchPaperRepository researchPaperRepository) {
        this.researchPaperRepository = researchPaperRepository;
    }

    public ResearchPaper savePaper(ResearchPaper paper) {
        return researchPaperRepository.save(paper);
    }

    public Page<ResearchPaper> getPapers(Integer year, String author, int page, int size) {
        String authorFilter = (author == null) ? "" : author.trim();
        return researchPaperRepository.filterPapers(year, authorFilter, PageRequest.of(page, size));
    }

    public Page<ResearchPaper> searchPapers(String query, int page, int size) {
        return researchPaperRepository.searchPapers(query.trim(), PageRequest.of(page, size));
    }

    public ResearchPaper getPaperById(Long id) {
        return researchPaperRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Research paper not found with id " + id));
    }

    public void deletePaper(Long id) {
        if (!researchPaperRepository.existsById(id)) {
            throw new ResourceNotFoundException("Research paper not found with id " + id);
        }
        researchPaperRepository.deleteById(id);
    }

    @Transactional
    public void addCitation(Long citingId, Long citedId) {
        if (citingId.equals(citedId)) {
            throw new IllegalArgumentException("A paper cannot cite itself");
        }
        ResearchPaper citing = getPaperById(citingId);
        ResearchPaper cited = getPaperById(citedId);
        citing.getCitedPapers().add(cited);
        researchPaperRepository.save(citing);
    }

    public List<ResearchPaper> getRelatedPapers(Long id) {
        getPaperById(id);
        Map<Long, ResearchPaper> related = new LinkedHashMap<>();
        for (ResearchPaper p : researchPaperRepository.findPapersCitedBy(id)) {
            related.put(p.getId(), p);
        }
        for (ResearchPaper p : researchPaperRepository.findPapersCiting(id)) {
            related.put(p.getId(), p);
        }
        return new ArrayList<>(related.values());
    }
}