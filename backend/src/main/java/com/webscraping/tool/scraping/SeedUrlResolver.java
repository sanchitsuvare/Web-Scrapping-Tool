package com.webscraping.tool.scraping;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.webscraping.tool.config.ScrapingProperties;
import com.webscraping.tool.validation.UrlValidator;

@Component
public class SeedUrlResolver {

    private static final Logger log = LoggerFactory.getLogger(SeedUrlResolver.class);
    private static final Pattern DOMAINISH = Pattern.compile("(?i)^[a-z0-9.-]+\\.[a-z]{2,}(/.*)?$");

    private final UrlValidator urlValidator;
    private final PageFetcher pageFetcher;
    private final ScrapingProperties properties;

    public SeedUrlResolver(UrlValidator urlValidator, PageFetcher pageFetcher, ScrapingProperties properties) {
        this.urlValidator = urlValidator;
        this.pageFetcher = pageFetcher;
        this.properties = properties;
    }

    public List<String> resolveFromSeedUrls(List<String> rawUrls) {
        Set<String> normalized = new LinkedHashSet<>();
        List<String> errors = new ArrayList<>();
        for (String raw : rawUrls) {
            Optional<String> url = urlValidator.normalizeHttpUrl(raw);
            if (url.isPresent()) {
                normalized.add(url.get());
            } else {
                errors.add(raw);
            }
        }
        if (!errors.isEmpty() && normalized.isEmpty()) {
            throw new IllegalArgumentException("No valid HTTP(S) URLs provided. Invalid values: " + errors);
        }
        if (!errors.isEmpty()) {
            log.warn("Skipping invalid seed URLs: {}", errors);
        }
        return limit(new ArrayList<>(normalized));
    }

    public List<String> resolveFromSearchQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Search query must not be empty");
        }
        String trimmed = query.trim();
        Set<String> urls = new LinkedHashSet<>();

        if (DOMAINISH.matcher(trimmed).matches() || trimmed.toLowerCase(Locale.ROOT).startsWith("http")) {
            urlValidator.normalizeHttpUrl(trimmed).ifPresent(urls::add);
        }

        urls.addAll(searchDuckDuckGo(trimmed));

        if (urls.isEmpty()) {
            String slug = trimmed.toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]+", "")
                    .replaceAll("^www", "");
            if (!slug.isEmpty()) {
                urlValidator.normalizeHttpUrl("https://www." + slug + ".com").ifPresent(urls::add);
            }
        }

        if (urls.isEmpty()) {
            throw new IllegalArgumentException(
                    "Could not resolve any candidate websites from search query: " + trimmed);
        }
        return limit(new ArrayList<>(urls));
    }

    private List<String> searchDuckDuckGo(String query) {
        List<String> found = new ArrayList<>();
        try {
            String encoded = URLEncoder.encode(query + " official website", StandardCharsets.UTF_8.name());
            String searchUrl = "https://html.duckduckgo.com/html/?q=" + encoded;
            PageFetcher.FetchResult fetch = pageFetcher.fetch(searchUrl);
            if (!fetch.isReachable() || fetch.getDocument() == null) {
                log.warn("DuckDuckGo search unavailable for query '{}': {}", query, fetch.getErrorMessage());
                return found;
            }
            Document document = fetch.getDocument();
            Elements links = document.select("a.result__a, a.result__url, a[href]");
            for (Element link : links) {
                String href = link.hasAttr("href") ? link.attr("abs:href") : "";
                if (href.isEmpty()) {
                    href = link.attr("href");
                }
                if (href.contains("uddg=")) {
                    int idx = href.indexOf("uddg=");
                    href = java.net.URLDecoder.decode(href.substring(idx + 5).split("&")[0], StandardCharsets.UTF_8.name());
                }
                Optional<String> normalized = urlValidator.normalizeHttpUrl(href);
                if (!normalized.isPresent()) {
                    continue;
                }
                String url = normalized.get();
                String host = url.replaceFirst("(?i)^https?://", "").split("/")[0];
                if (host.contains("duckduckgo.com") || host.contains("google.") || host.contains("bing.com")
                        || host.contains("facebook.com") || host.contains("linkedin.com")
                        || host.contains("youtube.com") || host.contains("twitter.com")
                        || host.contains("x.com")) {
                    continue;
                }
                found.add(url);
                if (found.size() >= properties.getMaxUrlsPerJob()) {
                    break;
                }
            }
        } catch (Exception ex) {
            log.warn("Search resolution failed for '{}': {}", query, ex.getMessage());
        }
        return found;
    }

    private List<String> limit(List<String> urls) {
        int max = properties.getMaxUrlsPerJob();
        if (urls.size() <= max) {
            return urls;
        }
        return new ArrayList<>(urls.subList(0, max));
    }
}
