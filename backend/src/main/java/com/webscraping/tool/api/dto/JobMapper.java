package com.webscraping.tool.api.dto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webscraping.tool.domain.Company;
import com.webscraping.tool.domain.ScrapeJob;
import com.webscraping.tool.util.JsonLists;

@Component
public class JobMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public ScrapeJobResponse toJobResponse(ScrapeJob job, boolean includeCompanies) {
        ScrapeJobResponse response = new ScrapeJobResponse();
        response.setId(job.getId());
        response.setInputType(job.getInputType());
        response.setSearchQuery(job.getSearchQuery());
        response.setSeedUrls(JsonLists.fromJson(job.getSeedUrlsJson()));
        response.setStatus(job.getStatus());
        response.setErrorMessage(job.getErrorMessage());
        response.setCreatedAt(job.getCreatedAt());
        response.setStartedAt(job.getStartedAt());
        response.setFinishedAt(job.getFinishedAt());
        if (includeCompanies) {
            response.setCompanies(job.getCompanies().stream()
                    .map(this::toCompanyResponse)
                    .collect(Collectors.toList()));
        }
        return response;
    }

    public CompanyResponse toCompanyResponse(Company company) {
        CompanyResponse response = new CompanyResponse();
        response.setId(company.getId());
        response.setName(company.getName());
        response.setWebsiteUrl(company.getWebsiteUrl());
        response.setEmails(JsonLists.fromJson(company.getEmailsJson()));
        response.setPhones(JsonLists.fromJson(company.getPhonesJson()));
        response.setSocialProfiles(readSocialMap(company.getSocialProfilesJson()));
        response.setAddress(company.getAddress());
        response.setDescription(company.getDescription());
        response.setYearFounded(company.getYearFounded());
        response.setCompanyStatus(company.getCompanyStatus());
        response.setProductsServices(company.getProductsServices());
        response.setIndustry(company.getIndustry());
        response.setExtractionLevel(company.getExtractionLevel());
        response.setScrapeStatus(company.getScrapeStatus());
        response.setErrorMessage(company.getErrorMessage());
        response.setCreatedAt(company.getCreatedAt());
        return response;
    }

    private Map<String, String> readSocialMap(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, String>>() {
            });
        } catch (Exception ex) {
            return Collections.emptyMap();
        }
    }

    public List<CompanyResponse> toCompanyResponses(List<Company> companies) {
        return companies.stream().map(this::toCompanyResponse).collect(Collectors.toList());
    }
}
