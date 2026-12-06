package com.webscraping.tool.scraping;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

/**
 * Company contact details often live on /contact or the homepage, not on deep
 * location/product pages. Collect a small set of same-site pages to enrich extraction.
 */
@Component
public class RelatedPageFinder {

    private static final String[] COMMON_PATHS = {
            "/",
            "/contact",
            "/contact-us",
            "/contactus",
            "/about",
            "/about-us",
            "/aboutus"
    };

    public List<String> findRelatedUrls(String seedUrl, Document seedDocument) {
        Set<String> urls = new LinkedHashSet<>();
        String origin = originOf(seedUrl);
        if (origin == null) {
            return List.of();
        }

        for (String path : COMMON_PATHS) {
            urls.add(origin + path);
        }

        if (seedDocument != null) {
            Elements links = seedDocument.select("a[href]");
            for (Element link : links) {
                String abs = link.absUrl("href");
                if (abs.isEmpty()) {
                    continue;
                }
                String lower = abs.toLowerCase(Locale.ROOT);
                if (!sameHost(origin, abs)) {
                    continue;
                }
                if (lower.contains("contact") || lower.contains("about") || lower.contains("reach-us")
                        || lower.contains("get-in-touch") || lower.contains("locations")) {
                    // Keep path only (drop query/hash noise)
                    urls.add(stripQuery(abs));
                }
                if (urls.size() >= 12) {
                    break;
                }
            }
        }

        // Never re-fetch the exact seed as a "related" page here; caller already has it.
        urls.remove(stripQuery(seedUrl));
        urls.remove(seedUrl);
        return new ArrayList<>(urls);
    }

    private String originOf(String url) {
        try {
            URI uri = URI.create(url);
            if (uri.getScheme() == null || uri.getHost() == null) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            sb.append(uri.getScheme().toLowerCase(Locale.ROOT)).append("://").append(uri.getHost().toLowerCase(Locale.ROOT));
            if (uri.getPort() > 0 && uri.getPort() != 80 && uri.getPort() != 443) {
                sb.append(':').append(uri.getPort());
            }
            return sb.toString();
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean sameHost(String origin, String candidate) {
        try {
            String host = URI.create(candidate).getHost();
            String originHost = URI.create(origin).getHost();
            if (host == null || originHost == null) {
                return false;
            }
            host = host.toLowerCase(Locale.ROOT);
            originHost = originHost.toLowerCase(Locale.ROOT);
            return host.equals(originHost) || host.endsWith("." + originHost) || originHost.endsWith("." + host);
        } catch (Exception ex) {
            return false;
        }
    }

    private String stripQuery(String url) {
        int q = url.indexOf('?');
        int h = url.indexOf('#');
        int cut = url.length();
        if (q >= 0) {
            cut = Math.min(cut, q);
        }
        if (h >= 0) {
            cut = Math.min(cut, h);
        }
        return url.substring(0, cut);
    }
}
