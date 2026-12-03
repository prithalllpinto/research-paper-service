package com.researchpaper.service.service;

import com.researchpaper.service.entity.ResearchPaper;
import com.researchpaper.service.exception.ResourceNotFoundException;
import com.researchpaper.service.repository.ResearchPaperRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResearchPaperServiceTest {

    @Mock
    private ResearchPaperRepository repository;

    @InjectMocks
    private ResearchPaperService service;

    private ResearchPaper paper(Long id, String title) {
        ResearchPaper p = new ResearchPaper();
        p.setId(id);
        p.setTitle(title);
        return p;
    }

    @Test
    void getPaperById_throwsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getPaperById(99L));
    }

    @Test
    void addCitation_rejectsSelfCitation() {
        assertThrows(IllegalArgumentException.class, () -> service.addCitation(1L, 1L));

        verifyNoInteractions(repository);
    }

    @Test
    void addCitation_savesCitedPaper() {
        ResearchPaper citing = paper(1L, "A");
        ResearchPaper cited = paper(2L, "B");
        when(repository.findById(1L)).thenReturn(Optional.of(citing));
        when(repository.findById(2L)).thenReturn(Optional.of(cited));

        service.addCitation(1L, 2L);

        assertTrue(citing.getCitedPapers().contains(cited));
        verify(repository).save(citing);
    }

    @Test
    void deletePaper_throwsWhenMissing() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deletePaper(5L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void getRelatedPapers_mergesCitedAndCitingWithoutDuplicates() {
        ResearchPaper main = paper(1L, "Main");
        ResearchPaper a = paper(2L, "A");
        ResearchPaper b = paper(3L, "B");
        when(repository.findById(1L)).thenReturn(Optional.of(main));
        when(repository.findPapersCitedBy(1L)).thenReturn(List.of(a, b));
        when(repository.findPapersCiting(1L)).thenReturn(List.of(b));

        List<ResearchPaper> related = service.getRelatedPapers(1L);

        assertEquals(2, related.size());
    }
}