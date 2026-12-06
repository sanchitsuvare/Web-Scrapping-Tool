package com.webscraping.tool.scraping;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.webscraping.tool.config.ScrapingProperties;

@Component
public class PageFetcher {

    private static final Logger log = LoggerFactory.getLogger(PageFetcher.class);

    private final ScrapingProperties properties;

    public PageFetcher(ScrapingProperties properties) {
        this.properties = properties;
    }

    public FetchResult fetch(String url) {
        try {
            Connection.Response response = Jsoup.connect(url)
                    .userAgent(properties.getUserAgent())
                    .timeout(properties.getReadTimeoutMs())
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .ignoreContentType(true)
                    .method(Connection.Method.GET)
                    .execute();

            int status = response.statusCode();
            if (status >= 400) {
                String message = "HTTP " + status + " when fetching " + url;
                log.warn(message);
                return FetchResult.unreachable(message);
            }

            Document document = response.parse();
            String finalUrl = response.url() == null ? url : response.url().toExternalForm();
            return FetchResult.ok(document, finalUrl);
        } catch (UnknownHostException ex) {
            String message = "Host not found for URL: " + url;
            log.warn(message);
            return FetchResult.unreachable(message);
        } catch (SocketTimeoutException ex) {
            String message = "Timed out while reaching URL: " + url;
            log.warn(message);
            return FetchResult.unreachable(message);
        } catch (HttpStatusException ex) {
            String message = "HTTP " + ex.getStatusCode() + " when fetching " + url;
            log.warn(message);
            return FetchResult.unreachable(message);
        } catch (IOException ex) {
            String message = "Network error fetching " + url + ": " + ex.getMessage();
            log.warn(message);
            return FetchResult.unreachable(message);
        } catch (Exception ex) {
            String message = "Unexpected error fetching " + url + ": " + ex.getMessage();
            log.error(message, ex);
            return FetchResult.failed(message);
        }
    }

    public static final class FetchResult {
        private final boolean reachable;
        private final boolean failed;
        private final Document document;
        private final String finalUrl;
        private final String errorMessage;

        private FetchResult(boolean reachable, boolean failed, Document document, String finalUrl, String errorMessage) {
            this.reachable = reachable;
            this.failed = failed;
            this.document = document;
            this.finalUrl = finalUrl;
            this.errorMessage = errorMessage;
        }

        public static FetchResult ok(Document document, String finalUrl) {
            return new FetchResult(true, false, document, finalUrl, null);
        }

        public static FetchResult unreachable(String message) {
            return new FetchResult(false, false, null, null, message);
        }

        public static FetchResult failed(String message) {
            return new FetchResult(false, true, null, null, message);
        }

        public boolean isReachable() {
            return reachable;
        }

        public boolean isFailed() {
            return failed;
        }

        public Document getDocument() {
            return document;
        }

        public String getFinalUrl() {
            return finalUrl;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
