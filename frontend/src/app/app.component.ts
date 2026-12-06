import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription, switchMap, timer } from 'rxjs';
import { CompanyResult, ScrapeJob } from './models';
import { ScrapeApiService } from './scrape-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit, OnDestroy {
  title = 'Web Scraping Tool';

  searchQuery = '';
  seedUrlsText = '';
  creating = false;
  errorMessage = '';
  apiUp = false;

  jobs: ScrapeJob[] = [];
  selectedJob: ScrapeJob | null = null;

  private pollSub?: Subscription;

  constructor(private readonly api: ScrapeApiService) {}

  ngOnInit(): void {
    this.api.health().subscribe({
      next: () => (this.apiUp = true),
      error: () => (this.apiUp = false)
    });
    this.refreshJobs(true);
  }

  ngOnDestroy(): void {
    this.stopPolling();
  }

  refreshJobs(maybeStartPolling = false): void {
    this.api.listJobs().subscribe({
      next: (jobs) => {
        this.apiUp = true;
        this.jobs = jobs;
        if (maybeStartPolling && this.hasActiveJobs(jobs)) {
          this.startPolling();
        }
      },
      error: (err) => {
        this.apiUp = false;
        this.setError(err);
      }
    });
  }

  submitJob(): void {
    this.errorMessage = '';
    const seedUrls = this.seedUrlsText
      .split(/\r?\n|,/)
      .map((v) => v.trim())
      .filter(Boolean);

    if (!this.searchQuery.trim() && seedUrls.length === 0) {
      this.errorMessage = 'Provide a search query or at least one seed URL.';
      return;
    }

    this.creating = true;
    this.api
      .createJob({
        searchQuery: this.searchQuery.trim() || undefined,
        seedUrls: seedUrls.length ? seedUrls : undefined
      })
      .subscribe({
        next: (job) => {
          this.creating = false;
          this.searchQuery = '';
          this.seedUrlsText = '';
          this.openJob(job.id);
          this.refreshJobs();
          this.startPolling();
        },
        error: (err) => {
          this.creating = false;
          this.setError(err);
        }
      });
  }

  openJob(id: number): void {
    this.api.getJob(id).subscribe({
      next: (job) => {
        this.selectedJob = job;
        if (this.isActiveStatus(job.status)) {
          this.startPolling();
        }
      },
      error: (err) => this.setError(err)
    });
  }

  exportJson(): void {
    if (!this.selectedJob) {
      return;
    }
    window.open(this.api.exportJsonUrl(this.selectedJob.id), '_blank');
  }

  exportCsv(): void {
    if (!this.selectedJob) {
      return;
    }
    window.open(this.api.exportCsvUrl(this.selectedJob.id), '_blank');
  }

  socialEntries(company: CompanyResult): Array<{ network: string; url: string }> {
    const profiles = company.socialProfiles || {};
    return Object.keys(profiles).map((network) => ({ network, url: profiles[network] }));
  }

  private startPolling(): void {
    if (this.pollSub && !this.pollSub.closed) {
      return;
    }
    // Poll only while scrapes are in flight; stop once every job is terminal.
    this.pollSub = timer(2000, 3000)
      .pipe(switchMap(() => this.api.listJobs()))
      .subscribe({
        next: (jobs) => {
          this.apiUp = true;
          this.jobs = jobs;

          if (this.selectedJob && this.isActiveStatus(this.selectedJob.status)) {
            this.openJob(this.selectedJob.id);
          } else if (this.selectedJob) {
            // Refresh selected job once more after it leaves PENDING/RUNNING.
            const latest = jobs.find((j) => j.id === this.selectedJob?.id);
            if (latest && latest.status !== this.selectedJob.status) {
              this.openJob(latest.id);
            }
          }

          if (!this.hasActiveJobs(jobs)) {
            this.stopPolling();
          }
        },
        error: () => {
          this.apiUp = false;
          this.stopPolling();
        }
      });
  }

  private stopPolling(): void {
    this.pollSub?.unsubscribe();
    this.pollSub = undefined;
  }

  private hasActiveJobs(jobs: ScrapeJob[]): boolean {
    return jobs.some((job) => this.isActiveStatus(job.status));
  }

  private isActiveStatus(status: string): boolean {
    return status === 'PENDING' || status === 'RUNNING';
  }

  private setError(err: unknown): void {
    const anyErr = err as { error?: { message?: string }; message?: string };
    this.errorMessage =
      anyErr?.error?.message || anyErr?.message || 'Request failed. Is the backend running on :8080?';
  }
}
