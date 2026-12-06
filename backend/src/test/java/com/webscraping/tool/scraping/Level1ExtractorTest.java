package com.webscraping.tool.scraping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import com.webscraping.tool.domain.ExtractionLevel;

class Level1ExtractorTest {

    private final Level1Extractor extractor = new Level1Extractor();

    @Test
    void extractsNameEmailAndPhone() {
        String html = ""
                + "<html><head><meta property='og:site_name' content='Acme Labs'/>"
                + "<title>Acme Labs | Home</title></head><body>"
                + "<a href='mailto:hello@acme.example'>Email</a>"
                + "<a href='tel:+1-415-555-0100'>Call</a>"
                + "<p>Reach us at ops@acme.example</p>"
                + "</body></html>";
        Document document = Jsoup.parse(html, "https://acme.example");

        ExtractionResult result = extractor.extract(document, "https://acme.example");

        assertEquals("Acme Labs", result.getName());
        assertEquals(ExtractionLevel.BASIC, result.getExtractionLevel());
        assertTrue(result.getEmails().contains("hello@acme.example"));
        assertTrue(result.getEmails().contains("ops@acme.example"));
        assertTrue(result.getPhones().stream().anyMatch(p -> p.contains("4155550100") || p.contains("415-555-0100") || p.contains("+14155550100")));
    }
}
