export type JobStatus = 'PENDING' | 'RUNNING' | 'COMPLETED' | 'PARTIAL' | 'FAILED';
export type InputType = 'SEARCH_QUERY' | 'SEED_URLS';
export type ExtractionLevel = 'BASIC' | 'MEDIUM' | 'ADVANCED';
export type CompanyScrapeStatus = 'SUCCESS' | 'PARTIAL' | 'UNREACHABLE' | 'FAILED';

export interface CompanyResult {
  id: number;
  name?: string;
  websiteUrl: string;
  emails: string[];
  phones: string[];
  socialProfiles: Record<string, string>;
  address?: string;
  description?: string;
  yearFounded?: number;
  companyStatus?: string;
  productsServices?: string;
  industry?: string;
  extractionLevel: ExtractionLevel;
  scrapeStatus: CompanyScrapeStatus;
  errorMessage?: string;
  createdAt?: string;
}

export interface ScrapeJob {
  id: number;
  inputType: InputType;
  searchQuery?: string;
  seedUrls: string[];
  status: JobStatus;
  errorMessage?: string;
  createdAt?: string;
  startedAt?: string;
  finishedAt?: string;
  companies: CompanyResult[];
}

export interface CreateJobPayload {
  searchQuery?: string;
  seedUrls?: string[];
}
