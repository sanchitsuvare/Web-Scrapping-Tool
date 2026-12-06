package com.webscraping.tool.scraping;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.ExtractionLevel;

@Component
public class CompanyScraper {

    private static final Logger log = LoggerFactory.getLogger(CompanyScraper.class);

    private final PageFetcher pageFetcher;
    private final Level1Extractor level1Extractor;

    public CompanyScraper(PageFetcher pageFetcher, Level1Extractor level1Extractor) {
        this.pageFetcher = pageFetcher;
        this.level1Extractor = level1Extractor;
    }

    /** Public entry point used by jobs; Level 2 enrichment is layered in a later commit. */
    public ExtractionResult scrape(String websiteUrl) {
        return scrapeLevel1(websiteUrl);
    }

    public ExtractionResult scrapeLevel1(String websiteUrl) {
        log.info("Level 1 scrape starting for {}", websiteUrl);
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
        log.info("Level 1 scrape finished for {} status={}", websiteUrl, result.getScrapeStatus());
        return result;
    }
}
