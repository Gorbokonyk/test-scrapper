package com.techstars.scraper.scheduler;

import com.techstars.scraper.dto.ScraperResponse;
import com.techstars.scraper.service.TechstarsScraper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScraperScheduler {

    private final TechstarsScraper scraper;

    @Scheduled(cron = "${scraper.schedule.cron:0 0 */6 * * *}")
    public void scheduledScrape() {
        log.info("Scheduled scrape starting...");
        ScraperResponse response = scraper.scrape();
        log.info("Scheduled scrape finished: new={}, updated={}, total={}",
                response.getNewJobsAdded(),
                response.getJobsUpdated(),
                response.getTotalProcessed());
    }

    @Scheduled(initialDelay = 10_000, fixedDelay = Long.MAX_VALUE)
    public void initialScrape() {
        log.info("Initial scrape on startup...");
        scraper.scrape();
    }
}
