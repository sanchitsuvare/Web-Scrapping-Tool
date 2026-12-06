package com.webscraping.tool.scraping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import com.webscraping.tool.domain.ExtractionLevel;

class Level2ExtractorTest {

    private final Level2Extractor extractor = new Level2Extractor();

    @Test
    void enrichesMediumFields() {
        String html = ""
                + "<html><head>"
                + "<meta name='description' content='Industrial sensors for smart factories.'/>"
                + "<meta name='industry' content='Manufacturing'/>"
                + "</head><body>"
                + "<a href='https://www.linkedin.com/company/acme'>LinkedIn</a>"
                + "<a href='https://twitter.com/acme'>Twitter</a>"
                + "<address>100 Market Street, San Francisco, CA</address>"
                + "<p>Founded in 2012, Acme builds reliable hardware.</p>"
                + "<ul class='services'><li>Sensor kits</li><li>Fleet analytics</li></ul>"
                + "</body></html>";
        Document document = Jsoup.parse(html, "https://acme.example");
        ExtractionResult result = new ExtractionResult();
        result.setWebsiteUrl("https://acme.example");
        result.setName("Acme");

        extractor.enrich(result, document);

        assertEquals(ExtractionLevel.MEDIUM, result.getExtractionLevel());
        assertEquals("Industrial sensors for smart factories.", result.getDescription());
        assertEquals("Manufacturing", result.getIndustry());
        assertEquals(Integer.valueOf(2012), result.getYearFounded());
        assertTrue(result.getAddress().contains("Market Street"));
        assertTrue(result.getSocialProfiles().containsKey("linkedin"));
        assertTrue(result.getProductsServices().contains("Sensor kits"));
    }
}
