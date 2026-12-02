package com.example.tcscanner.service;

import com.example.tcscanner.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicesTest {

    @Test
    void badgeMatchesScore() {
        assertEquals("Safe", AiAnalysisService.badgeFor(2));
        assertEquals("Caution", AiAnalysisService.badgeFor(5));
        assertEquals("High Risk", AiAnalysisService.badgeFor(9));
    }

    @Test
    void shortPastedTextIsRejected() {
        ScraperService scraper = new ScraperService();
        assertThrows(ApiException.class, () -> scraper.cleanPastedText("too short"));
    }

    @Test
    void localhostIsBlocked() {
        ScraperService scraper = new ScraperService();
        assertThrows(ApiException.class, () -> scraper.fetchAndClean("http://localhost:8080"));
    }
}
