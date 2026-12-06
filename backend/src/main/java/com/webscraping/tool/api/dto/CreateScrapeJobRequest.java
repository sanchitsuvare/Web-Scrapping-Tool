package com.webscraping.tool.api.dto;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Size;

public class CreateScrapeJobRequest {

    @Size(max = 512)
    private String searchQuery;

    @Size(max = 20)
    private List<@Size(max = 1024) String> seedUrls = new ArrayList<>();

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    public List<String> getSeedUrls() {
        return seedUrls;
    }

    public void setSeedUrls(List<String> seedUrls) {
        this.seedUrls = seedUrls;
    }

    @AssertTrue(message = "Provide either searchQuery or at least one seedUrl")
    public boolean isValidInput() {
        boolean hasQuery = searchQuery != null && !searchQuery.trim().isEmpty();
        boolean hasSeeds = seedUrls != null && seedUrls.stream().anyMatch(u -> u != null && !u.trim().isEmpty());
        return hasQuery || hasSeeds;
    }
}
