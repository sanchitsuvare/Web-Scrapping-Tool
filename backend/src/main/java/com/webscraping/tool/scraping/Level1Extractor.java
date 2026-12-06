package com.webscraping.tool.scraping;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.ExtractionLevel;

@Component
public class Level1Extractor {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(?:\\+?\\d{1,3}[\\s.-]?)?(?:\\(?\\d{2,4}\\)?[\\s.-]?)?\\d{3,4}[\\s.-]?\\d{3,4}");

    public ExtractionResult extract(Document document, String websiteUrl) {
        ExtractionResult result = new ExtractionResult();
        result.setWebsiteUrl(websiteUrl);
        result.setExtractionLevel(ExtractionLevel.BASIC);
        result.setScrapeStatus(CompanyScrapeStatus.SUCCESS);

        result.setName(extractName(document));
        result.setEmails(extractEmails(document));
        result.setPhones(extractPhones(document));

        if (isBlank(result.getName()) && result.getEmails().isEmpty() && result.getPhones().isEmpty()) {
            result.setScrapeStatus(CompanyScrapeStatus.PARTIAL);
            result.setErrorMessage("Page reachable but basic contact fields were not found");
        } else if (isBlank(result.getName()) || (result.getEmails().isEmpty() && result.getPhones().isEmpty())) {
            result.setScrapeStatus(CompanyScrapeStatus.PARTIAL);
        }

        return result;
    }

    String extractName(Document document) {
        Element ogTitle = document.selectFirst("meta[property=og:site_name]");
        if (ogTitle != null && !isBlank(ogTitle.attr("content"))) {
            return clean(ogTitle.attr("content"));
        }

        Element applicationName = document.selectFirst("meta[name=application-name]");
        if (applicationName != null && !isBlank(applicationName.attr("content"))) {
            return clean(applicationName.attr("content"));
        }

        String title = document.title();
        if (!isBlank(title)) {
            String[] parts = title.split("[|\\-–—:]");
            String cleaned = parts[0].trim();
            // Titles like "Home | Shiamak Davar International" — prefer the brand side
            if (parts.length > 1 && isGenericTitle(cleaned)) {
                cleaned = parts[parts.length - 1].trim();
            }
            if (!cleaned.isEmpty() && !isGenericTitle(cleaned)) {
                return clean(cleaned);
            }
        }

        Element h1 = document.selectFirst("h1");
        if (h1 != null && !isBlank(h1.text())) {
            return clean(h1.text());
        }
        return null;
    }

    List<String> extractEmails(Document document) {
        Set<String> emails = new LinkedHashSet<>();

        Elements mailto = document.select("a[href^=mailto:]");
        for (Element link : mailto) {
            String href = link.attr("href");
            String email = href.replaceFirst("(?i)mailto:", "").split("\\?")[0].trim();
            if (looksLikeEmail(email)) {
                emails.add(email.toLowerCase(Locale.ROOT));
            }
        }

        Matcher matcher = EMAIL_PATTERN.matcher(document.text());
        while (matcher.find()) {
            String email = matcher.group().toLowerCase(Locale.ROOT);
            if (isPlausibleEmail(email)) {
                emails.add(email);
            }
        }
        return new ArrayList<>(emails);
    }

    private boolean isPlausibleEmail(String email) {
        if (email == null) {
            return false;
        }
        if (email.endsWith(".png") || email.endsWith(".jpg") || email.endsWith(".jpeg")
                || email.endsWith(".gif") || email.endsWith(".webp") || email.endsWith(".svg")) {
            return false;
        }
        String local = email.substring(0, email.indexOf('@'));
        // Reject phone-number text glued onto emails in dense page content
        if (local.matches("\\d{4,}.*") || local.matches(".*\\d{6,}.*")) {
            return false;
        }
        return looksLikeEmail(email);
    }

    List<String> extractPhones(Document document) {
        Set<String> phones = new LinkedHashSet<>();

        Elements telLinks = document.select("a[href^=tel:]");
        for (Element link : telLinks) {
            String href = link.attr("href").replaceFirst("(?i)tel:", "").trim();
            String normalized = normalizePhone(href);
            if (normalized != null) {
                phones.add(normalized);
            }
        }

        Matcher matcher = PHONE_PATTERN.matcher(document.text());
        while (matcher.find() && phones.size() < 10) {
            String normalized = normalizePhone(matcher.group());
            if (normalized != null) {
                phones.add(normalized);
            }
        }
        return new ArrayList<>(phones);
    }

    private String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        // tel: links sometimes include trailing junk like "\" from escaped HTML/JSON
        String cleaned = raw.replace("\\", "").split("[;,]")[0].trim();
        String digits = cleaned.replaceAll("[^0-9+]", "");
        String justDigits = digits.replace("+", "");
        if (justDigits.length() < 7 || justDigits.length() > 15) {
            return null;
        }
        // Avoid years / zip-like noise that slipped through
        if (justDigits.matches("20\\d{2}") || justDigits.matches("19\\d{2}")) {
            return null;
        }
        return digits;
    }

    private boolean looksLikeEmail(String value) {
        return value != null && EMAIL_PATTERN.matcher(value).matches();
    }

    private boolean isGenericTitle(String value) {
        if (isBlank(value)) {
            return true;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.equals("home")
                || lower.equals("welcome")
                || lower.equals("index")
                || lower.equals("untitled")
                || lower.equals("get in touch")
                || lower.equals("contact us")
                || lower.equals("contact")
                || lower.equals("about us")
                || lower.equals("about");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.replaceAll("\\s+", " ").trim();
    }
}
