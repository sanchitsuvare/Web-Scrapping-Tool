CREATE TABLE scrape_jobs (
    id              BIGSERIAL PRIMARY KEY,
    input_type      VARCHAR(32)  NOT NULL,
    search_query    VARCHAR(512),
    seed_urls_json  TEXT,
    status          VARCHAR(32)  NOT NULL,
    error_message   TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    started_at      TIMESTAMPTZ,
    finished_at     TIMESTAMPTZ
);

CREATE INDEX idx_scrape_jobs_status ON scrape_jobs (status);
CREATE INDEX idx_scrape_jobs_created_at ON scrape_jobs (created_at DESC);

-- Level 1 + Level 2 company fields. Level 3 enrichment columns are nullable placeholders.
CREATE TABLE companies (
    id                   BIGSERIAL PRIMARY KEY,
    scrape_job_id        BIGINT       NOT NULL REFERENCES scrape_jobs (id) ON DELETE CASCADE,
    name                 VARCHAR(512),
    website_url          VARCHAR(1024) NOT NULL,
    emails_json          TEXT,
    phones_json          TEXT,
    social_profiles_json TEXT,
    address              TEXT,
    description          TEXT,
    year_founded         INTEGER,
    company_status       VARCHAR(128),
    products_services    TEXT,
    industry             VARCHAR(256),
    -- Level 3 extension points (unused in this pass)
    enrichment_json      TEXT,
    competitor_notes     TEXT,
    extraction_level     VARCHAR(32)  NOT NULL DEFAULT 'BASIC',
    scrape_status        VARCHAR(32)  NOT NULL,
    error_message        TEXT,
    raw_payload_json     TEXT,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_companies_job_id ON companies (scrape_job_id);
CREATE INDEX idx_companies_website ON companies (website_url);
