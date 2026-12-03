package com.researchpaper.service.service;

import com.researchpaper.service.dto.ReadingListItem;
import com.researchpaper.service.entity.ReadingListEntry;
import com.researchpaper.service.entity.ReadingStatus;
import com.researchpaper.service.entity.ResearchPaper;
import com.researchpaper.service.exception.ResourceNotFoundException;
import com.researchpaper.service.repository.ReadingListRepository;
import com.researchpaper.service.repository.ResearchPaperRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReadingListService {

    private final ReadingListRepository readingListRepository;
    private final ResearchPaperRepository researchPaperRepository;

    public ReadingListService(ReadingListRepository readingListRepository,
                              ResearchPaperRepository researchPaperRepository) {
        this.readingListRepository = readingListRepository;
        this.researchPaperRepository = researchPaperRepository;
    }

    @Transactional
    public ReadingListItem add(String username, Long paperId) {
        ResearchPaper paper = researchPaperRepository.findById(paperId)
                .orElseThrow(() -> new ResourceNotFoundException("Research paper not found with id " + paperId));
        if (readingListRepository.existsByUsernameAndPaperId(username, paperId)) {
            throw new IllegalArgumentException("Paper is already in your reading list");
        }
        ReadingListEntry entry = new ReadingListEntry();
        entry.setUsername(username);
        entry.setPaper(paper);
        return toItem(readingListRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<ReadingListItem> list(String username, ReadingStatus status) {
        List<ReadingListEntry> entries = (status == null)
                ? readingListRepository.findByUsernameOrderByAddedAtDesc(username)
                : readingListRepository.findByUsernameAndStatusOrderByAddedAtDesc(username, status);
        return entries.stream().map(this::toItem).toList();
    }

    @Transactional
    public ReadingListItem updateStatus(String username, Long paperId, ReadingStatus status) {
        ReadingListEntry entry = findEntry(username, paperId);
        entry.setStatus(status);
        return toItem(readingListRepository.save(entry));
    }

    @Transactional
    public void remove(String username, Long paperId) {
        readingListRepository.delete(findEntry(username, paperId));
    }

    private ReadingListEntry findEntry(String username, Long paperId) {
        return readingListRepository.findByUsernameAndPaperId(username, paperId)
                .orElseThrow(() -> new ResourceNotFoundException("Paper " + paperId + " is not in your reading list"));
    }

    private ReadingListItem toItem(ReadingListEntry e) {
        ResearchPaper p = e.getPaper();
        return new ReadingListItem(p.getId(), p.getTitle(), p.getAuthors(),
                p.getPublicationYear(), e.getStatus(), e.getAddedAt());
    }
}