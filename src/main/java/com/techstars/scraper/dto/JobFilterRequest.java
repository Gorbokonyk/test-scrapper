package com.techstars.scraper.dto;

import lombok.Data;

@Data
public class JobFilterRequest {
    private String title;
    private String company;
    private String location;
    private String tag;
    private int page = 0;
    private int size = 20;
    private String sortBy = "createdAt";
    private String sortDir = "desc";
}
