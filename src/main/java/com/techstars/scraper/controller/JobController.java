package com.techstars.scraper.controller;

import com.techstars.scraper.dto.JobDto;
import com.techstars.scraper.dto.ScraperResponse;
import com.techstars.scraper.service.JobService;
import com.techstars.scraper.service.TechstarsScraper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final TechstarsScraper scraper;

    @GetMapping("/jobs")
    public ResponseEntity<List<JobDto>> getJobs() {
        return ResponseEntity.ok(jobService.findJobs());
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<JobDto> getJobById(@PathVariable Long id) {
        return jobService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping("/scraper/run")
    public ResponseEntity<ScraperResponse> triggerScrape() {
        ScraperResponse response = scraper.scrape();
        return ResponseEntity.ok(response);
    }
}
