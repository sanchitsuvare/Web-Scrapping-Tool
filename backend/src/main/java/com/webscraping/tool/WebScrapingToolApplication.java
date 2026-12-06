package com.webscraping.tool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

import com.webscraping.tool.config.ScrapingProperties;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties(ScrapingProperties.class)
public class WebScrapingToolApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebScrapingToolApplication.class, args);
    }
}
