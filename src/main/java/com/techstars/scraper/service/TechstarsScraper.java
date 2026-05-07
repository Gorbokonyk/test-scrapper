package com.techstars.scraper.service;

import com.techstars.scraper.dto.ScraperResponse;
import com.techstars.scraper.entity.Job;
import com.techstars.scraper.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class TechstarsScraper {

    private static final String BASE_URL = "https://jobs.techstars.com";
    private static final String JOBS_URL = BASE_URL + "/jobs";
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; TechstarsScraper/1.0)";

    private final JobRepository jobRepository;

    @Value("${scraper.thread-pool-size:5}")
    private int threadPoolSize;

    @Value("${scraper.request-delay-ms:1000}")
    private long requestDelayMs;

    public ScraperResponse scrape() {
        LocalDateTime startedAt = LocalDateTime.now();
        AtomicInteger newCount = new AtomicInteger(0);
        AtomicInteger updatedCount = new AtomicInteger(0);

        log.info("Starting Techstars scraper at {}", startedAt);

        List<Job> scrapedJobs = new ArrayList<>();
        try {
            scrapedJobs = scrapeAllJobs();
        } catch (Exception e) {
            log.error("Failed to scrape jobs: {}", e.getMessage(), e);
            return ScraperResponse.builder()
                    .status("ERROR")
                    .message("Scraping failed: " + e.getMessage())
                    .startedAt(startedAt)
                    .finishedAt(LocalDateTime.now())
                    .build();
        }

        ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
        List<Future<Job>> futures = new ArrayList<>();

        for (Job job : scrapedJobs) {
            futures.add(executor.submit(() -> enrichJobWithDetails(job)));
        }

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Executor interrupted while waiting for completion");
        }

        for (Future<Job> future : futures) {
            try {
                Job enrichedJob = future.get();
                saveOrUpdateJob(enrichedJob, newCount, updatedCount);
            } catch (Exception e) {
                log.warn("Failed to process job: {}", e.getMessage());
            }
        }

        LocalDateTime finishedAt = LocalDateTime.now();
        log.info("Scraping complete. New: {}, Updated: {}, Total processed: {}",
                newCount.get(), updatedCount.get(), scrapedJobs.size());

        return ScraperResponse.builder()
                .status("SUCCESS")
                .newJobsAdded(newCount.get())
                .jobsUpdated(updatedCount.get())
                .totalProcessed(scrapedJobs.size())
                .startedAt(startedAt)
                .finishedAt(finishedAt)
                .message("Scraping completed successfully")
                .build();
    }

    private List<Job> scrapeAllJobs() throws IOException {
        List<Job> jobs = new ArrayList<>();
        log.info("Fetching jobs list from {}", JOBS_URL);

        Document doc = Jsoup.connect(JOBS_URL)
                .userAgent(USER_AGENT)
                .timeout(30_000)
                .get();

        Elements jobCards = doc.select("div[data-testid='job-list-item']");

        if (jobCards.isEmpty()) {
            jobCards = doc.select(".job-list-item, [class*='JobListItem'], li[class*='job']");
        }

        log.info("Found {} job cards on listing page", jobCards.size());

        for (Element card : jobCards) {
            try {
                Job job = parseJobCard(card);
                if (job != null) {
                    jobs.add(job);
                }
            } catch (Exception e) {
                log.warn("Failed to parse job card: {}", e.getMessage());
            }
        }

        return jobs;
    }

    private Job parseJobCard(Element card) {
        Element titleLink = card.selectFirst("a[data-testid='job-title-link']");
        if (titleLink == null) return null;

        String href = titleLink.attr("href");
        String jobUrl;
        jobUrl = urlCheck(href);

        String title = titleLink.text().trim(); // "Production Supervisor - 2nd Shift"

        String company = getTextBySelectors(card, "a[data-testid='link']", "[itemprop='name']");

        String location = getTextBySelectors(card, "span.sc-aXZVg.hYaoSM");

        Element dateEl = card.selectFirst("[itemprop='datePosted']");
        String postedAt = (dateEl != null) ? dateEl.attr("content") : "Today";

        Set<String> tags = new HashSet<>();
        Elements tagEls = card.select("[data-testid='tag']");
        for (Element tag : tagEls) {
            tags.add(tag.text().trim());
        }

        return Job.builder()
                .externalId(extractExternalId(jobUrl))
                .title(title)
                .companyName(company)
                .location(location)
                .jobUrl(jobUrl)
                .tags(tags)
                .postedAt(postedAt)
                .build();
    }

    private static String urlCheck(String href) {
        String jobUrl;
        if (href.startsWith("http")) {
            jobUrl = href;
        } else if (href.startsWith("/")) {
            jobUrl = BASE_URL + href;
        } else {
            jobUrl = BASE_URL + "/" + href;
        }
        return jobUrl;
    }

    private Job enrichJobWithDetails(Job job) {
        if (job.getJobUrl() == null || job.getJobUrl().isBlank()) {
            return job;
        }

        try {
            Thread.sleep(requestDelayMs);
            Document detail = Jsoup.connect(job.getJobUrl())
                    .userAgent(USER_AGENT)
                    .timeout(30_000)
                    .get();

            String description = getTextBySelectors(detail,
                    "[data-testid='job-description']",
                    ".job-description",
                    "[class*='description']",
                    "article",
                    ".content");

            if (description != null && !description.isBlank()) {
                job.setDescription(description.length() > 10000
                        ? description.substring(0, 10000)
                        : description);
            }


            log.debug("Enriched job: {} at {}", job.getTitle(), job.getCompanyName());
        } catch (Exception e) {
            log.warn("Could not fetch details for job {}: {}", job.getJobUrl(), e.getMessage());
        }

        return job;
    }

    private void saveOrUpdateJob(Job job, AtomicInteger newCount, AtomicInteger updatedCount) {
        try {
            Optional<Job> existing = jobRepository.findByExternalId(job.getExternalId());
            if (existing.isPresent()) {
                Job existingJob = existing.get();
                existingJob.setTitle(job.getTitle());
                existingJob.setCompanyName(job.getCompanyName());
                existingJob.setLocation(job.getLocation());
                existingJob.setDescription(job.getDescription());
                existingJob.setTags(job.getTags());
                jobRepository.save(existingJob);
                updatedCount.incrementAndGet();
            } else {
                jobRepository.save(job);
                newCount.incrementAndGet();
            }
        } catch (Exception e) {
            log.error("Failed to save job {}: {}", job.getExternalId(), e.getMessage());
        }
    }

    private String getTextBySelectors(Element el, String... selectors) {
        for (String selector : selectors) {
            Element found = el.selectFirst(selector);
            if (found != null) {
                String text = found.text().trim();
                if (!text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }

    private String extractExternalId(String href) {
        if (href == null || href.isBlank()) return UUID.randomUUID().toString();
        String cleanHref = href.split("\\?")[0].replaceAll("/$", "");
        String[] parts = cleanHref.split("/");
        return parts[parts.length - 1];
    }
}
