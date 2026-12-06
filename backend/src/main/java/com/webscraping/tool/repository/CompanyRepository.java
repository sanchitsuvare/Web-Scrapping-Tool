package com.webscraping.tool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.webscraping.tool.domain.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByScrapeJobIdOrderByIdAsc(Long scrapeJobId);
}
