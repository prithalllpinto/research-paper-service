package com.researchpaper.service.controller;

import com.researchpaper.service.entity.ResearchPaper;
import com.researchpaper.service.service.ResearchPaperService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/papers")
public class ResearchPaperController {

    private final ResearchPaperService researchPaperService;

    public ResearchPaperController(ResearchPaperService researchPaperService) {
        this.researchPaperService = researchPaperService;
    }

    @PostMapping
    public ResponseEntity<ResearchPaper> createPaper(@Valid @RequestBody ResearchPaper paper) {
        return ResponseEntity.status(HttpStatus.CREATED).body(researchPaperService.savePaper(paper));
    }

    @GetMapping
    public Page<ResearchPaper> getPapers(@RequestParam(required = false) Integer year,
                                         @RequestParam(required = false) String author,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        return researchPaperService.getPapers(year, author, page, size);
    }

    @GetMapping("/search")
    public Page<ResearchPaper> searchPapers(@RequestParam String query,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return researchPaperService.searchPapers(query, page, size);
    }

    @GetMapping("/{id}")
    public ResearchPaper getPaperById(@PathVariable Long id) {
        return researchPaperService.getPaperById(id);
    }

    @PostMapping("/{id}/citations/{citedId}")
    public ResponseEntity<Void> addCitation(@PathVariable Long id, @PathVariable Long citedId) {
        researchPaperService.addCitation(id, citedId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}/related")
    public List<ResearchPaper> getRelatedPapers(@PathVariable Long id) {
        return researchPaperService.getRelatedPapers(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaper(@PathVariable Long id) {
        researchPaperService.deletePaper(id);
        return ResponseEntity.noContent().build();
    }
}