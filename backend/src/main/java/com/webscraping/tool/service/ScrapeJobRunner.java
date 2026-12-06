package com.webscraping.tool.service;

import java.time.Instant;
import java.util.List;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.webscraping.tool.domain.Company;
import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.JobStatus;
import com.webscraping.tool.domain.ScrapeJob;
import com.webscraping.tool.repository.ScrapeJobRepository;
import com.webscraping.tool.scraping.CompanyScraper;
import com.webscraping.tool.scraping.ExtractionResult;
import com.webscraping.tool.util.JsonLists;

@Service
public class ScrapeJobRunner {

    private static final Logger log = LoggerFactory.getLogger(ScrapeJobRunner.class);

    private final ScrapeJobRepository scrapeJobRepository;
    private final CompanyScraper companyScraper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ScrapeJobRunner(ScrapeJobRepository scrapeJobRepository, CompanyScraper companyScraper) {
        this.scrapeJobRepository = scrapeJobRepository;
        this.companyScraper = companyScraper;
    }

    @Transactional
    public void execute(Long jobId) {
        ScrapeJob job = scrapeJobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Scrape job not found: " + jobId));

        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job.setErrorMessage(null);
        scrapeJobRepository.save(job);

        List<String> urls = JsonLists.fromJson(job.getSeedUrlsJson());
        int success = 0;
        int failed = 0;

        try {
            for (String url : urls) {
                try {
                    ExtractionResult extraction = companyScraper.scrape(url);
                    Company company = toCompanyEntity(extraction);
                    job.addCompany(company);
                    if (extraction.getScrapeStatus() == CompanyScrapeStatus.SUCCESS
                            || extraction.getScrapeStatus() == CompanyScrapeStatus.PARTIAL) {
                        success++;
                    } else {
                        failed++;
                    }
                } catch (Exception ex) {
                    failed++;
                    log.error("Failed scraping {}: {}", url, ex.getMessage(), ex);
                    Company company = new Company();
                    company.setWebsiteUrl(url);
                    company.setScrapeStatus(CompanyScrapeStatus.FAILED);
                    company.setErrorMessage("Unexpected scrape failure: " + ex.getMessage());
                    job.addCompany(company);
                }
            }

            if (success == 0 && failed > 0) {
                job.setStatus(JobStatus.FAILED);
                job.setErrorMessage("All candidate URLs failed or were unreachable");
            } else if (failed > 0) {
                job.setStatus(JobStatus.PARTIAL);
            } else {
                job.setStatus(JobStatus.COMPLETED);
            }
        } catch (Exception ex) {
            log.error("Job {} failed: {}", jobId, ex.getMessage(), ex);
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(ex.getMessage());
        } finally {
            job.setFinishedAt(Instant.now());
            scrapeJobRepository.save(job);
        }
    }

    private Company toCompanyEntity(ExtractionResult extraction) {
        Company company = new Company();
        company.setName(extraction.getName());
        company.setWebsiteUrl(extraction.getWebsiteUrl());
        company.setEmailsJson(JsonLists.toJson(extraction.getEmails()));
        company.setPhonesJson(JsonLists.toJson(extraction.getPhones()));
        try {
            company.setSocialProfilesJson(objectMapper.writeValueAsString(extraction.getSocialProfiles()));
        } catch (Exception ex) {
            company.setSocialProfilesJson("{}");
        }
        company.setAddress(extraction.getAddress());
        company.setDescription(extraction.getDescription());
        company.setYearFounded(extraction.getYearFounded());
        company.setCompanyStatus(extraction.getCompanyStatus());
        company.setProductsServices(extraction.getProductsServices());
        company.setIndustry(extraction.getIndustry());
        company.setExtractionLevel(extraction.getExtractionLevel());
        company.setScrapeStatus(extraction.getScrapeStatus());
        company.setErrorMessage(extraction.getErrorMessage());
        company.setRawPayloadJson(JsonLists.writeObject(extraction));
        return company;
    }
}
