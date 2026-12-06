package com.webscraping.tool.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.webscraping.tool.domain.ScrapeJob;

public interface ScrapeJobRepository extends JpaRepository<ScrapeJob, Long> {

    List<ScrapeJob> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "companies")
    @Query("SELECT j FROM ScrapeJob j WHERE j.id = :id")
    Optional<ScrapeJob> findDetailedById(@Param("id") Long id);
}
