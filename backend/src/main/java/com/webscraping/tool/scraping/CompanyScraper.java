package com.webscraping.tool.scraping;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.ExtractionLevel;

@Component
public class CompanyScraper {

    private static final Logger log = LoggerFactory.getLogger(CompanyScraper.class);
    private static final int MAX_RELATED_PAGES = 5;

    private final PageFetcher pageFetcher;
    private final Level1Extractor level1Extractor;
    private final Level2Extractor level2Extractor;
    private final RelatedPageFinder relatedPageFinder;
    private final ExtractionMerger extractionMerger;

    public CompanyScraper(PageFetcher pageFetcher,
                          Level1Extractor level1Extractor,
                          Level2Extractor level2Extractor,
                          RelatedPageFinder relatedPageFinder,
                          ExtractionMerger extractionMerger) {
        this.pageFetcher = pageFetcher;
        this.level1Extractor = level1Extractor;
        this.level2Extractor = level2Extractor;
        this.relatedPageFinder = relatedPageFinder;
        this.extractionMerger = extractionMerger;
    }

    public ExtractionResult scrape(String websiteUrl) {
        log.info("Scrape starting for {}", websiteUrl);
        PageFetcher.FetchResult fetch = pageFetcher.fetch(websiteUrl);
        if (!fetch.isReachable()) {
            ExtractionResult failed = new ExtractionResult();
            failed.setWebsiteUrl(websiteUrl);
            failed.setExtractionLevel(ExtractionLevel.BASIC);
            failed.setScrapeStatus(fetch.isFailed() ? CompanyScrapeStatus.FAILED : CompanyScrapeStatus.UNREACHABLE);
            failed.setErrorMessage(fetch.getErrorMessage());
            return failed;
        }

        ExtractionResult result = level1Extractor.extract(fetch.getDocument(), fetch.getFinalUrl());
        level2Extractor.enrich(result, fetch.getDocument());

        // Deep pages (locations/products) often lack contact info; enrich from homepage/contact/about.
        List<String> related = relatedPageFinder.findRelatedUrls(fetch.getFinalUrl(), fetch.getDocument());
        int fetched = 0;
        for (String relatedUrl : related) {
            if (fetched >= MAX_RELATED_PAGES) {
                break;
            }
            // Skip extra pages once we already have solid contact data, but always try contact-ish URLs.
            boolean looksLikeContact = relatedUrl.toLowerCase().contains("contact")
                    || relatedUrl.toLowerCase().contains("about")
                    || relatedUrl.endsWith("/");
            if (!looksLikeContact
                    && !result.getEmails().isEmpty()
                    && !result.getPhones().isEmpty()) {
                continue;
            }

            PageFetcher.FetchResult relatedFetch = pageFetcher.fetch(relatedUrl);
            fetched++;
            if (!relatedFetch.isReachable() || relatedFetch.getDocument() == null) {
                log.info("Related page skipped {}: {}", relatedUrl, relatedFetch.getErrorMessage());
                continue;
            }
            log.info("Enriching from related page {}", relatedUrl);
            ExtractionResult relatedResult = level1Extractor.extract(relatedFetch.getDocument(), relatedFetch.getFinalUrl());
            level2Extractor.enrich(relatedResult, relatedFetch.getDocument());
            extractionMerger.mergeInto(result, relatedResult);
        }

        // Keep the user-provided/seed URL as the primary website reference.
        result.setWebsiteUrl(fetch.getFinalUrl() != null ? fetch.getFinalUrl() : websiteUrl);

        log.info("Scrape finished for {} level={} status={} emails={} phones={}",
                websiteUrl,
                result.getExtractionLevel(),
                result.getScrapeStatus(),
                result.getEmails().size(),
                result.getPhones().size());
        return result;
    }
}
