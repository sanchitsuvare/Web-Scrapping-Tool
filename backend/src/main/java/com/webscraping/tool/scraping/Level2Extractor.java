package com.webscraping.tool.scraping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
public class Level2Extractor {

    private static final Pattern YEAR_FOUNDED = Pattern.compile(
            "(?i)(?:founded|established|since)\\s*(?:in\\s*)?(19\\d{2}|20\\d{2})");
    private static final Pattern BARE_YEAR = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");

    private static final Map<String, String> SOCIAL_HOSTS = new LinkedHashMap<>();

    static {
        SOCIAL_HOSTS.put("linkedin.com", "linkedin");
        SOCIAL_HOSTS.put("twitter.com", "twitter");
        SOCIAL_HOSTS.put("x.com", "twitter");
        SOCIAL_HOSTS.put("facebook.com", "facebook");
        SOCIAL_HOSTS.put("instagram.com", "instagram");
        SOCIAL_HOSTS.put("youtube.com", "youtube");
        SOCIAL_HOSTS.put("github.com", "github");
    }

    public void enrich(ExtractionResult result, Document document) {
        if (result.getScrapeStatus() == CompanyScrapeStatus.UNREACHABLE
                || result.getScrapeStatus() == CompanyScrapeStatus.FAILED
                || document == null) {
            return;
        }

        result.setSocialProfiles(extractSocialProfiles(document));
        result.setDescription(firstNonBlank(
                metaContent(document, "og:description"),
                metaContent(document, "description"),
                metaName(document, "description"),
                firstParagraph(document)));
        result.setAddress(extractAddress(document));
        result.setYearFounded(extractYearFounded(document));
        result.setCompanyStatus(extractStatus(document));
        result.setProductsServices(extractProductsServices(document));
        result.setIndustry(extractIndustry(document));
        result.setExtractionLevel(ExtractionLevel.MEDIUM);

        boolean hasMedium = !result.getSocialProfiles().isEmpty()
                || !isBlank(result.getDescription())
                || !isBlank(result.getAddress())
                || result.getYearFounded() != null
                || !isBlank(result.getProductsServices())
                || !isBlank(result.getIndustry());

        if (!hasMedium && result.getScrapeStatus() == CompanyScrapeStatus.SUCCESS) {
            // Keep SUCCESS for Level 1 completeness; MEDIUM simply had nothing extra.
            return;
        }
        if (result.getScrapeStatus() == CompanyScrapeStatus.PARTIAL && hasMedium) {
            // Still partial overall if basic contact was thin, but medium fields may be present.
            return;
        }
    }

    Map<String, String> extractSocialProfiles(Document document) {
        Map<String, String> profiles = new LinkedHashMap<>();
        Elements links = document.select("a[href]");
        for (Element link : links) {
            String href = link.absUrl("href");
            if (isBlank(href)) {
                href = link.attr("href");
            }
            String lower = href.toLowerCase(Locale.ROOT);
            for (Map.Entry<String, String> entry : SOCIAL_HOSTS.entrySet()) {
                if (lower.contains(entry.getKey()) && !profiles.containsKey(entry.getValue())) {
                    profiles.put(entry.getValue(), href.split("\\?")[0]);
                }
            }
        }
        return profiles;
    }

    String extractAddress(Document document) {
        Element address = document.selectFirst("address");
        if (address != null && !isBlank(address.text())) {
            return clean(address.text());
        }

        Elements items = document.select("[itemprop=address], .address, .contact-address, #address");
        for (Element item : items) {
            if (!isBlank(item.text()) && item.text().length() < 300) {
                return clean(item.text());
            }
        }

        Matcher matcher = Pattern.compile(
                "(?i)\\d{1,5}\\s+[\\w.\\s]+(?:street|st|road|rd|avenue|ave|blvd|lane|ln|drive|dr)[\\w\\s,.-]{0,80}")
                .matcher(document.text());
        if (matcher.find()) {
            return clean(matcher.group());
        }
        return null;
    }

    Integer extractYearFounded(Document document) {
        String text = document.text();
        Matcher founded = YEAR_FOUNDED.matcher(text);
        if (founded.find()) {
            return Integer.parseInt(founded.group(1));
        }

        Element foundedMeta = document.selectFirst(
                "meta[property=business:founded], meta[name=founded], *[itemprop=foundingDate]");
        if (foundedMeta != null) {
            String content = firstNonBlank(foundedMeta.attr("content"), foundedMeta.text());
            if (content != null) {
                Matcher year = BARE_YEAR.matcher(content);
                if (year.find()) {
                    return Integer.parseInt(year.group(1));
                }
            }
        }
        return null;
    }

    String extractStatus(Document document) {
        String text = document.text().toLowerCase(Locale.ROOT);
        if (text.contains("we're hiring") || text.contains("we are hiring") || text.contains("open positions")) {
            return "Active (hiring)";
        }
        if (text.contains("acquired by") || text.contains("now part of")) {
            return "Acquired";
        }
        if (text.contains("closed permanently") || text.contains("out of business")) {
            return "Closed";
        }
        if (!isBlank(document.title())) {
            return "Active";
        }
        return null;
    }

    String extractProductsServices(Document document) {
        Set<String> items = new LinkedHashSet<>();
        Elements productish = document.select(
                "[itemprop=makesOffer], .product, .service, .services li, .products li, #services li, #products li");
        for (Element element : productish) {
            String value = clean(element.text());
            if (!isBlank(value) && value.length() < 120) {
                items.add(value);
            }
            if (items.size() >= 8) {
                break;
            }
        }

        if (items.isEmpty()) {
            Element about = document.selectFirst("meta[name=keywords]");
            if (about != null && !isBlank(about.attr("content"))) {
                String[] parts = about.attr("content").split(",");
                for (String part : parts) {
                    String value = clean(part);
                    if (!isBlank(value)) {
                        items.add(value);
                    }
                    if (items.size() >= 8) {
                        break;
                    }
                }
            }
        }

        if (items.isEmpty()) {
            return null;
        }
        return String.join("; ", new ArrayList<>(items));
    }

    String extractIndustry(Document document) {
        String fromMeta = firstNonBlank(
                metaContent(document, "og:type"),
                metaName(document, "industry"),
                metaName(document, "category"));
        if (fromMeta != null && !"website".equalsIgnoreCase(fromMeta)) {
            return clean(fromMeta);
        }

        String text = document.text().toLowerCase(Locale.ROOT);
        String[] industries = {
                "software", "fintech", "healthcare", "education", "ecommerce", "e-commerce",
                "manufacturing", "logistics", "consulting", "telecommunications", "media",
                "energy", "automotive", "retail", "insurance", "real estate"
        };
        List<String> hits = new ArrayList<>();
        for (String industry : industries) {
            if (text.contains(industry)) {
                hits.add(capitalize(industry));
            }
            if (hits.size() >= 3) {
                break;
            }
        }
        return hits.isEmpty() ? null : String.join(", ", hits);
    }

    private String firstParagraph(Document document) {
        Elements paragraphs = document.select("p");
        for (Element paragraph : paragraphs) {
            String text = clean(paragraph.text());
            if (text != null && text.length() > 40 && text.length() < 400) {
                return text;
            }
        }
        return null;
    }

    private String metaContent(Document document, String property) {
        Element meta = document.selectFirst("meta[property=" + property + "]");
        return meta == null ? null : clean(meta.attr("content"));
    }

    private String metaName(Document document, String name) {
        Element meta = document.selectFirst("meta[name=" + name + "]");
        return meta == null ? null : clean(meta.attr("content"));
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String clean(String value) {
        return value == null ? null : value.replaceAll("\\s+", " ").trim();
    }

    private String capitalize(String value) {
        if (isBlank(value)) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }
}
