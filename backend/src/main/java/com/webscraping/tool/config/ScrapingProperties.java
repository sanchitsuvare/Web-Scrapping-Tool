package com.webscraping.tool.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "scraping")
public class ScrapingProperties {

    private int connectTimeoutMs = 8000;
    private int readTimeoutMs = 12000;
    private String userAgent = "WebScrapingTool/0.1 (+local-demo; respectful-bot)";
    private int maxUrlsPerJob = 20;

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public int getMaxUrlsPerJob() {
        return maxUrlsPerJob;
    }

    public void setMaxUrlsPerJob(int maxUrlsPerJob) {
        this.maxUrlsPerJob = maxUrlsPerJob;
    }
}
