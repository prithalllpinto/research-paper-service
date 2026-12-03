package com.researchpaper.service.dto;

import com.researchpaper.service.entity.ReadingStatus;

import java.time.LocalDateTime;

public record ReadingListItem(
        Long paperId,
        String title,
        String authors,
        Integer publicationYear,
        ReadingStatus status,
        LocalDateTime addedAt) {
}