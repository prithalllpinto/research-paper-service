package com.researchpaper.service.service;

import com.researchpaper.service.dto.ReadingListItem;
import com.researchpaper.service.entity.ReadingListEntry;
import com.researchpaper.service.entity.ReadingStatus;
import com.researchpaper.service.entity.ResearchPaper;
import com.researchpaper.service.exception.ResourceNotFoundException;
import com.researchpaper.service.repository.ReadingListRepository;
import com.researchpaper.service.repository.ResearchPaperRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReadingListServiceTest {

    @Mock
    private ReadingListRepository readingListRepository;

    @Mock
    private ResearchPaperRepository researchPaperRepository;

    @InjectMocks
    private ReadingListService service;

    private ResearchPaper paper(Long id) {
        ResearchPaper p = new ResearchPaper();
        p.setId(id);
        p.setTitle("Paper " + id);
        return p;
    }

    @Test
    void add_throwsWhenPaperMissing() {
        when(researchPaperRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.add("anita", 9L));
        verifyNoInteractions(readingListRepository);
    }

    @Test
    void add_rejectsDuplicate() {
        when(researchPaperRepository.findById(2L)).thenReturn(Optional.of(paper(2L)));
        when(readingListRepository.existsByUsernameAndPaperId("anita", 2L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.add("anita", 2L));
        verify(readingListRepository, never()).save(any());
    }

    @Test
    void add_createsUnreadEntry() {
        when(researchPaperRepository.findById(2L)).thenReturn(Optional.of(paper(2L)));
        when(readingListRepository.existsByUsernameAndPaperId("anita", 2L)).thenReturn(false);
        when(readingListRepository.save(any(ReadingListEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        ReadingListItem item = service.add("anita", 2L);

        assertEquals(2L, item.paperId());
        assertEquals(ReadingStatus.UNREAD, item.status());
    }

    @Test
    void updateStatus_changesStatus() {
        ReadingListEntry entry = new ReadingListEntry();
        entry.setUsername("anita");
        entry.setPaper(paper(2L));
        when(readingListRepository.findByUsernameAndPaperId("anita", 2L)).thenReturn(Optional.of(entry));
        when(readingListRepository.save(any(ReadingListEntry.class))).thenAnswer(inv -> inv.getArgument(0));

        ReadingListItem item = service.updateStatus("anita", 2L, ReadingStatus.READ);

        assertEquals(ReadingStatus.READ, item.status());
    }

    @Test
    void remove_throwsWhenNotInList() {
        when(readingListRepository.findByUsernameAndPaperId("anita", 7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.remove("anita", 7L));
        verify(readingListRepository, never()).delete(any());
    }
}