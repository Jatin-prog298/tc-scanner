package com.example.tcscanner.model;

import java.util.List;

/** What we send back to the browser. */
public record AnalysisResult(int riskScore, String badge, String summary, List<RedFlag> redFlags) {}
