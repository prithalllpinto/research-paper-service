package com.researchpaper.service.controller;

import com.researchpaper.service.dto.ReadingListItem;
import com.researchpaper.service.entity.ReadingStatus;
import com.researchpaper.service.service.ReadingListService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reading-list")
public class ReadingListController {

    private final ReadingListService readingListService;

    public ReadingListController(ReadingListService readingListService) {
        this.readingListService = readingListService;
    }

    @PostMapping("/{paperId}")
    public ResponseEntity<ReadingListItem> add(@PathVariable Long paperId, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(readingListService.add(auth.getName(), paperId));
    }

    @GetMapping
    public List<ReadingListItem> list(@RequestParam(required = false) ReadingStatus status, Authentication auth) {
        return readingListService.list(auth.getName(), status);
    }

    @PatchMapping("/{paperId}")
    public ReadingListItem updateStatus(@PathVariable Long paperId,
                                        @RequestParam ReadingStatus status,
                                        Authentication auth) {
        return readingListService.updateStatus(auth.getName(), paperId, status);
    }

    @DeleteMapping("/{paperId}")
    public ResponseEntity<Void> remove(@PathVariable Long paperId, Authentication auth) {
        readingListService.remove(auth.getName(), paperId);
        return ResponseEntity.noContent().build();
    }
}