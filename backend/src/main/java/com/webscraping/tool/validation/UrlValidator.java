package com.webscraping.tool.validation;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
public class UrlValidator {

    public Optional<String> normalizeHttpUrl(String raw) {
        if (raw == null) {
            return Optional.empty();
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }

        String candidate = trimmed;
        if (!candidate.matches("(?i)^https?://.*")) {
            candidate = "https://" + candidate;
        }

        try {
            URI uri = new URI(candidate);
            URL url = uri.toURL();
            String protocol = url.getProtocol().toLowerCase(Locale.ROOT);
            if (!"http".equals(protocol) && !"https".equals(protocol)) {
                return Optional.empty();
            }
            if (url.getHost() == null || url.getHost().trim().isEmpty()) {
                return Optional.empty();
            }
            if (!url.getHost().contains(".")) {
                return Optional.empty();
            }
            String normalized = url.getProtocol() + "://" + url.getHost().toLowerCase(Locale.ROOT);
            if (url.getPort() != -1) {
                normalized += ":" + url.getPort();
            }
            String path = url.getPath();
            if (path != null && !path.isEmpty() && !"/".equals(path)) {
                normalized += path;
            }
            return Optional.of(normalized);
        } catch (URISyntaxException | MalformedURLException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    public boolean isValidHttpUrl(String raw) {
        return normalizeHttpUrl(raw).isPresent();
    }
}
