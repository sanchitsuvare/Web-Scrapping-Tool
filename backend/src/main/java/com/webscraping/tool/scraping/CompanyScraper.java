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
    private final Level2Extractor level2Extractor;

    public CompanyScraper(PageFetcher pageFetcher,
                          Level1Extractor level1Extractor,
                          Level2Extractor level2Extractor) {
        this.pageFetcher = pageFetcher;
        this.level1Extractor = level1Extractor;
        this.level2Extractor = level2Extractor;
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
        log.info("Scrape finished for {} level={} status={}",
                websiteUrl, result.getExtractionLevel(), result.getScrapeStatus());
        return result;
    }
}
