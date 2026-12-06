package com.webscraping.tool.domain;

import java.time.Instant;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scrape_job_id", nullable = false)
    private ScrapeJob scrapeJob;

    @Column(length = 512)
    private String name;

    @Column(name = "website_url", nullable = false, length = 1024)
    private String websiteUrl;

    @Column(name = "emails_json", columnDefinition = "TEXT")
    private String emailsJson;

    @Column(name = "phones_json", columnDefinition = "TEXT")
    private String phonesJson;

    @Column(name = "social_profiles_json", columnDefinition = "TEXT")
    private String socialProfilesJson;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "year_founded")
    private Integer yearFounded;

    @Column(name = "company_status", length = 128)
    private String companyStatus;

    @Column(name = "products_services", columnDefinition = "TEXT")
    private String productsServices;

    @Column(length = 256)
    private String industry;

    /** Reserved for Level 3 external enrichment payloads. */
    @Column(name = "enrichment_json", columnDefinition = "TEXT")
    private String enrichmentJson;

    /** Reserved for Level 3 competitor / market notes. */
    @Column(name = "competitor_notes", columnDefinition = "TEXT")
    private String competitorNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "extraction_level", nullable = false, length = 32)
    private ExtractionLevel extractionLevel = ExtractionLevel.BASIC;

    @Enumerated(EnumType.STRING)
    @Column(name = "scrape_status", nullable = false, length = 32)
    private CompanyScrapeStatus scrapeStatus;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "raw_payload_json", columnDefinition = "TEXT")
    private String rawPayloadJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public ScrapeJob getScrapeJob() {
        return scrapeJob;
    }

    public void setScrapeJob(ScrapeJob scrapeJob) {
        this.scrapeJob = scrapeJob;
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

    public String getEmailsJson() {
        return emailsJson;
    }

    public void setEmailsJson(String emailsJson) {
        this.emailsJson = emailsJson;
    }

    public String getPhonesJson() {
        return phonesJson;
    }

    public void setPhonesJson(String phonesJson) {
        this.phonesJson = phonesJson;
    }

    public String getSocialProfilesJson() {
        return socialProfilesJson;
    }

    public void setSocialProfilesJson(String socialProfilesJson) {
        this.socialProfilesJson = socialProfilesJson;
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

    public String getEnrichmentJson() {
        return enrichmentJson;
    }

    public void setEnrichmentJson(String enrichmentJson) {
        this.enrichmentJson = enrichmentJson;
    }

    public String getCompetitorNotes() {
        return competitorNotes;
    }

    public void setCompetitorNotes(String competitorNotes) {
        this.competitorNotes = competitorNotes;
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

    public String getRawPayloadJson() {
        return rawPayloadJson;
    }

    public void setRawPayloadJson(String rawPayloadJson) {
        this.rawPayloadJson = rawPayloadJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
