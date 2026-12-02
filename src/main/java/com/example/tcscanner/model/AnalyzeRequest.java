package com.example.tcscanner.model;

/** What the browser sends us. Fill either url OR text. */
public record AnalyzeRequest(String url, String text) {}
