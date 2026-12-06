package com.webscraping.tool.api;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.webscraping.tool.api.dto.CreateScrapeJobRequest;
import com.webscraping.tool.api.dto.ScrapeJobResponse;
import com.webscraping.tool.service.ScrapeJobService;

@RestController
@RequestMapping("/api/jobs")
public class ScrapeJobController {

    private final ScrapeJobService scrapeJobService;

    public ScrapeJobController(ScrapeJobService scrapeJobService) {
        this.scrapeJobService = scrapeJobService;
    }

    @PostMapping
    public ScrapeJobResponse create(@Valid @RequestBody CreateScrapeJobRequest request) {
        ScrapeJobResponse created = scrapeJobService.createJob(request);
        scrapeJobService.runJobAsync(created.getId());
        return created;
    }

    @GetMapping
    public List<ScrapeJobResponse> list() {
        return scrapeJobService.listJobs();
    }

    @GetMapping("/{id}")
    public ScrapeJobResponse get(@PathVariable Long id) {
        return scrapeJobService.getJob(id);
    }

    @GetMapping("/{id}/export.json")
    public ResponseEntity<String> exportJson(@PathVariable Long id) {
        String body = scrapeJobService.exportJobJson(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"job-" + id + ".json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }

    @GetMapping(value = "/{id}/export.csv", produces = "text/csv")
    public ResponseEntity<String> exportCsv(@PathVariable Long id) {
        String body = scrapeJobService.exportJobCsv(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"job-" + id + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(body);
    }
}
