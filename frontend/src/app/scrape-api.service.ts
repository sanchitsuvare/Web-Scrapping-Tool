import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateJobPayload, ScrapeJob } from './models';

@Injectable({ providedIn: 'root' })
export class ScrapeApiService {
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  health(): Observable<{ status: string }> {
    return this.http.get<{ status: string }>(`${this.baseUrl}/health`);
  }

  listJobs(): Observable<ScrapeJob[]> {
    return this.http.get<ScrapeJob[]>(`${this.baseUrl}/jobs`);
  }

  getJob(id: number): Observable<ScrapeJob> {
    return this.http.get<ScrapeJob>(`${this.baseUrl}/jobs/${id}`);
  }

  createJob(payload: CreateJobPayload): Observable<ScrapeJob> {
    return this.http.post<ScrapeJob>(`${this.baseUrl}/jobs`, payload);
  }

  exportJsonUrl(id: number): string {
    return `${this.baseUrl}/jobs/${id}/export.json`;
  }

  exportCsvUrl(id: number): string {
    return `${this.baseUrl}/jobs/${id}/export.csv`;
  }
}
