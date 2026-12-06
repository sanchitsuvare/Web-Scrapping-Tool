package com.webscraping.tool.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.webscraping.tool.api.dto.CreateScrapeJobRequest;
import com.webscraping.tool.api.dto.JobMapper;
import com.webscraping.tool.api.dto.ScrapeJobResponse;
import com.webscraping.tool.domain.InputType;
import com.webscraping.tool.domain.JobStatus;
import com.webscraping.tool.domain.ScrapeJob;
import com.webscraping.tool.repository.ScrapeJobRepository;
import com.webscraping.tool.scraping.SeedUrlResolver;
import com.webscraping.tool.util.JsonLists;

@Service
public class ScrapeJobService {

    private static final Logger log = LoggerFactory.getLogger(ScrapeJobService.class);

    private final ScrapeJobRepository scrapeJobRepository;
    private final SeedUrlResolver seedUrlResolver;
    private final ScrapeJobRunner scrapeJobRunner;
    private final JobMapper jobMapper;

    public ScrapeJobService(ScrapeJobRepository scrapeJobRepository,
                            SeedUrlResolver seedUrlResolver,
                            ScrapeJobRunner scrapeJobRunner,
                            JobMapper jobMapper) {
        this.scrapeJobRepository = scrapeJobRepository;
        this.seedUrlResolver = seedUrlResolver;
        this.scrapeJobRunner = scrapeJobRunner;
        this.jobMapper = jobMapper;
    }

    @Transactional
    public ScrapeJobResponse createJob(CreateScrapeJobRequest request) {
        boolean hasSeeds = request.getSeedUrls() != null
                && request.getSeedUrls().stream().anyMatch(u -> u != null && !u.trim().isEmpty());

        ScrapeJob job = new ScrapeJob();
        List<String> urls;
        if (hasSeeds) {
            urls = seedUrlResolver.resolveFromSeedUrls(request.getSeedUrls());
            job.setInputType(InputType.SEED_URLS);
            job.setSeedUrlsJson(JsonLists.toJson(urls));
            if (request.getSearchQuery() != null && !request.getSearchQuery().trim().isEmpty()) {
                job.setSearchQuery(request.getSearchQuery().trim());
            }
        } else {
            urls = seedUrlResolver.resolveFromSearchQuery(request.getSearchQuery());
            job.setInputType(InputType.SEARCH_QUERY);
            job.setSearchQuery(request.getSearchQuery().trim());
            job.setSeedUrlsJson(JsonLists.toJson(urls));
        }

        job.setStatus(JobStatus.PENDING);
        ScrapeJob saved = scrapeJobRepository.save(job);
        log.info("Created scrape job id={} urls={}", saved.getId(), urls.size());
        return jobMapper.toJobResponse(saved, false);
    }

    @Async("scrapeExecutor")
    public void runJobAsync(Long jobId) {
        scrapeJobRunner.execute(jobId);
    }

    public List<ScrapeJobResponse> listJobs() {
        return scrapeJobRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(job -> jobMapper.toJobResponse(job, false))
                .collect(Collectors.toList());
    }

    public ScrapeJobResponse getJob(Long id) {
        ScrapeJob job = scrapeJobRepository.findDetailedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Scrape job not found: " + id));
        return jobMapper.toJobResponse(job, true);
    }

    public String exportJobJson(Long id) {
        return JsonLists.writeObject(getJob(id));
    }

    public String exportJobCsv(Long id) {
        ScrapeJobResponse job = getJob(id);
        StringBuilder sb = new StringBuilder();
        sb.append("jobId,name,websiteUrl,emails,phones,socialProfiles,address,description,yearFounded,")
                .append("companyStatus,productsServices,industry,extractionLevel,scrapeStatus,errorMessage\n");
        for (var company : job.getCompanies()) {
            sb.append(csv(job.getId()))
                    .append(',').append(csv(company.getName()))
                    .append(',').append(csv(company.getWebsiteUrl()))
                    .append(',').append(csv(join(company.getEmails())))
                    .append(',').append(csv(join(company.getPhones())))
                    .append(',').append(csv(company.getSocialProfiles() == null ? "" : company.getSocialProfiles().toString()))
                    .append(',').append(csv(company.getAddress()))
                    .append(',').append(csv(company.getDescription()))
                    .append(',').append(csv(company.getYearFounded() == null ? "" : company.getYearFounded().toString()))
                    .append(',').append(csv(company.getCompanyStatus()))
                    .append(',').append(csv(company.getProductsServices()))
                    .append(',').append(csv(company.getIndustry()))
                    .append(',').append(csv(company.getExtractionLevel() == null ? "" : company.getExtractionLevel().name()))
                    .append(',').append(csv(company.getScrapeStatus() == null ? "" : company.getScrapeStatus().name()))
                    .append(',').append(csv(company.getErrorMessage()))
                    .append('\n');
        }
        return sb.toString();
    }

    private String join(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        return String.join("|", values);
    }

    private String csv(Object value) {
        String raw = value == null ? "" : String.valueOf(value);
        String escaped = raw.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
