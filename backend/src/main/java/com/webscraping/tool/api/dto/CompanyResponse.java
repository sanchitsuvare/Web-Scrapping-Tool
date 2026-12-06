package com.webscraping.tool.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.webscraping.tool.domain.CompanyScrapeStatus;
import com.webscraping.tool.domain.ExtractionLevel;

public class CompanyResponse {

    private Long id;
    private String name;
    private String websiteUrl;
    private List<String> emails;
    private List<String> phones;
    private Map<String, String> socialProfiles;
    private String address;
    private String description;
    private Integer yearFounded;
    private String companyStatus;
    private String productsServices;
    private String industry;
    private ExtractionLevel extractionLevel;
    private CompanyScrapeStatus scrapeStatus;
    private String errorMessage;
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public List<String> getEmails() {
        return emails;
    }

    public void setEmails(List<String> emails) {
        this.emails = emails;
    }

    public List<String> getPhones() {
        return phones;
    }

    public void setPhones(List<String> phones) {
        this.phones = phones;
    }

    public Map<String, String> getSocialProfiles() {
        return socialProfiles;
    }

    public void setSocialProfiles(Map<String, String> socialProfiles) {
        this.socialProfiles = socialProfiles;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getYearFounded() {
        return yearFounded;
    }

    public void setYearFounded(Integer yearFounded) {
        this.yearFounded = yearFounded;
    }

    public String getCompanyStatus() {
        return companyStatus;
    }

    public void setCompanyStatus(String companyStatus) {
        this.companyStatus = companyStatus;
    }

    public String getProductsServices() {
        return productsServices;
    }

    public void setProductsServices(String productsServices) {
        this.productsServices = productsServices;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public ExtractionLevel getExtractionLevel() {
        return extractionLevel;
    }

    public void setExtractionLevel(ExtractionLevel extractionLevel) {
        this.extractionLevel = extractionLevel;
    }

    public CompanyScrapeStatus getScrapeStatus() {
        return scrapeStatus;
    }

    public void setScrapeStatus(CompanyScrapeStatus scrapeStatus) {
        this.scrapeStatus = scrapeStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
