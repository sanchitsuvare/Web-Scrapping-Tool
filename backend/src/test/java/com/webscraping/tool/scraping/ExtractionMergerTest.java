package com.webscraping.tool.scraping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.webscraping.tool.domain.CompanyScrapeStatus;

class ExtractionMergerTest {

    private final ExtractionMerger merger = new ExtractionMerger();

    @Test
    void mergesContactFieldsAndPrefersBrandNameOverCity() {
        ExtractionResult locationPage = new ExtractionResult();
        locationPage.setName("Mumbai");
        locationPage.setDescription("Dance classes in Mumbai.");
        locationPage.setScrapeStatus(CompanyScrapeStatus.PARTIAL);

        ExtractionResult contactPage = new ExtractionResult();
        contactPage.setName("Shiamak Davar");
        contactPage.setEmails(List.of("mumbai@shiamak.com"));
        contactPage.setPhones(List.of("+912261543000"));
        contactPage.setScrapeStatus(CompanyScrapeStatus.SUCCESS);

        merger.mergeInto(locationPage, contactPage);

        assertEquals("Shiamak Davar", locationPage.getName());
        assertTrue(locationPage.getEmails().contains("mumbai@shiamak.com"));
        assertTrue(locationPage.getPhones().contains("+912261543000"));
        assertEquals(CompanyScrapeStatus.SUCCESS, locationPage.getScrapeStatus());
    }
}
