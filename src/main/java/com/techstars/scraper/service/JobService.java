package com.techstars.scraper.service;

import com.techstars.scraper.dto.JobDto;
import com.techstars.scraper.dto.JobFilterRequest;
import com.techstars.scraper.dto.JobMapper;
import com.techstars.scraper.entity.Job;
import com.techstars.scraper.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobService {

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    public List<JobDto> findJobs() {
        return jobRepository.findAll()
                .stream()
                .map(jobMapper::toDto)
                .toList();
    }

    public Optional<JobDto> findById(Long id) {
        return jobRepository.findById(id).map(jobMapper::toDto);
    }
}
