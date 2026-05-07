package com.techstars.scraper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {
    private Long id;
    private String title;
    private String companyName;
    private String location;
    private String description;
    private String jobUrl;
    private Set<String> tags;
    private String postedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
