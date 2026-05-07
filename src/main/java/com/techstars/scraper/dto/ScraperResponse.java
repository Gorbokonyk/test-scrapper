package com.techstars.scraper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScraperResponse {
    private String status;
    private int newJobsAdded;
    private int jobsUpdated;
    private int totalProcessed;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private String message;
}
