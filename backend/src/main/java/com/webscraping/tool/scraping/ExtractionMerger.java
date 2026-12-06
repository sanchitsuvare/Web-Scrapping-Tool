package com.webscraping.tool.scraping;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.ExtractionLevel;

@Component
public class ExtractionMerger {

    public void mergeInto(ExtractionResult target, ExtractionResult extra) {
        if (extra == null) {
            return;
        }

        target.setName(preferCompanyName(target.getName(), extra.getName(), brandHint(target.getWebsiteUrl())));
        target.setEmails(unionLists(target.getEmails(), extra.getEmails()));
        target.setPhones(unionLists(target.getPhones(), extra.getPhones()));

        Map<String, String> social = new LinkedHashMap<>(target.getSocialProfiles());
        if (extra.getSocialProfiles() != null) {
            extra.getSocialProfiles().forEach(social::putIfAbsent);
        }
        target.setSocialProfiles(social);

        if (isBlank(target.getAddress())) {
            target.setAddress(extra.getAddress());
        }
        if (isBlank(target.getDescription()) || longer(extra.getDescription(), target.getDescription())) {
            if (!isBlank(extra.getDescription())) {
                target.setDescription(extra.getDescription());
            }
        }
        if (target.getYearFounded() == null) {
            target.setYearFounded(extra.getYearFounded());
        }
        if (isBlank(target.getCompanyStatus())) {
            target.setCompanyStatus(extra.getCompanyStatus());
        }
        if (isBlank(target.getProductsServices())) {
            target.setProductsServices(extra.getProductsServices());
        } else if (!isBlank(extra.getProductsServices())
                && !target.getProductsServices().contains(extra.getProductsServices())) {
            target.setProductsServices(target.getProductsServices() + "; " + extra.getProductsServices());
        }
        if (isBlank(target.getIndustry())) {
            target.setIndustry(extra.getIndustry());
        }

        if (extra.getExtractionLevel() == ExtractionLevel.MEDIUM) {
            target.setExtractionLevel(ExtractionLevel.MEDIUM);
        }

        refreshStatus(target);
    }

    private void refreshStatus(ExtractionResult result) {
        boolean hasBasicContact = !result.getEmails().isEmpty() || !result.getPhones().isEmpty();
        boolean hasName = !isBlank(result.getName());
        if (hasName && hasBasicContact) {
            result.setScrapeStatus(CompanyScrapeStatus.SUCCESS);
            result.setErrorMessage(null);
        } else if (hasName || hasBasicContact
                || !isBlank(result.getDescription())
                || !result.getSocialProfiles().isEmpty()) {
            result.setScrapeStatus(CompanyScrapeStatus.PARTIAL);
            if (!hasBasicContact) {
                result.setErrorMessage("Page reachable; contact email/phone not found on scraped pages");
            }
        }
    }

    String preferCompanyName(String current, String candidate) {
        return preferCompanyName(current, candidate, null);
    }

    String preferCompanyName(String current, String candidate, String brandHint) {
        if (isBlank(current)) {
            return candidate;
        }
        if (isBlank(candidate)) {
            return current;
        }
        boolean currentHasBrand = containsBrand(current, brandHint);
        boolean candidateHasBrand = containsBrand(candidate, brandHint);
        if (candidateHasBrand && !currentHasBrand) {
            return candidate;
        }
        if (currentHasBrand && !candidateHasBrand) {
            return current;
        }
        // Prefer brand-like names over short location titles (e.g. "Mumbai")
        if (looksLikeLocationOnly(current) && !looksLikeLocationOnly(candidate)) {
            return candidate;
        }
        if (!looksLikeLocationOnly(current) && looksLikeLocationOnly(candidate)) {
            return current;
        }
        // Prefer shorter brand names over marketing taglines
        if (looksLikeTagline(candidate) && !looksLikeTagline(current)) {
            return current;
        }
        if (looksLikeTagline(current) && !looksLikeTagline(candidate)) {
            return candidate;
        }
        return current;
    }

    private String brandHint(String websiteUrl) {
        if (isBlank(websiteUrl)) {
            return null;
        }
        try {
            String host = java.net.URI.create(websiteUrl).getHost();
            if (host == null) {
                return null;
            }
            host = host.toLowerCase(Locale.ROOT).replace("www.", "");
            int dot = host.indexOf('.');
            return dot > 0 ? host.substring(0, dot) : host;
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean containsBrand(String name, String brandHint) {
        if (isBlank(name) || isBlank(brandHint) || brandHint.length() < 3) {
            return false;
        }
        return name.toLowerCase(Locale.ROOT).contains(brandHint.toLowerCase(Locale.ROOT));
    }

    private boolean looksLikeLocationOnly(String name) {
        if (isBlank(name)) {
            return true;
        }
        // Single short token like "Mumbai" / "London" — not multi-word brands
        String[] parts = name.trim().split("\\s+");
        return parts.length == 1 && name.length() <= 24;
    }

    private boolean looksLikeTagline(String name) {
        if (isBlank(name)) {
            return false;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return name.length() > 40
                || lower.contains(" to the world")
                || lower.contains("welcome to")
                || lower.startsWith("the best")
                || lower.equals("get in touch")
                || lower.equals("contact us")
                || lower.equals("contact")
                || lower.equals("about us")
                || lower.equals("about")
                || lower.contains("behind the movement")
                || lower.contains("icon behind");
    }

    private java.util.List<String> unionLists(java.util.List<String> a, java.util.List<String> b) {
        Set<String> values = new LinkedHashSet<>();
        if (a != null) {
            values.addAll(a);
        }
        if (b != null) {
            values.addAll(b);
        }
        return new java.util.ArrayList<>(values);
    }

    private boolean longer(String a, String b) {
        int la = a == null ? 0 : a.length();
        int lb = b == null ? 0 : b.length();
        return la > lb;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
