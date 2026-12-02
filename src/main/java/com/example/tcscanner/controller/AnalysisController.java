package com.example.tcscanner.controller;

import com.example.tcscanner.exception.ApiException;
import com.example.tcscanner.model.AnalysisResult;
import com.example.tcscanner.model.AnalyzeRequest;
import com.example.tcscanner.service.AiAnalysisService;
import com.example.tcscanner.service.ScraperService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The front door: POST /api/analyze */
@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final ScraperService scraper;
    private final AiAnalysisService ai;

    // Spring injects the two services automatically (dependency injection)
    public AnalysisController(ScraperService scraper, AiAnalysisService ai) {
        this.scraper = scraper;
        this.ai = ai;
    }

    @PostMapping("/analyze")
    public AnalysisResult analyze(@RequestBody AnalyzeRequest request) {
        String text;
        if (request.text() != null && !request.text().isBlank()) {
            text = scraper.cleanPastedText(request.text());
        } else if (request.url() != null && !request.url().isBlank()) {
            text = scraper.fetchAndClean(request.url());
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter a URL or paste some text.");
        }
        return ai.analyze(text);
    }
}
