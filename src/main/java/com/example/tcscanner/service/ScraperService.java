package com.example.tcscanner.service;

import com.example.tcscanner.exception.ApiException;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.UnsupportedMimeTypeException;
import org.jsoup.nodes.Document;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

/** Downloads a web page and turns it into clean plain text. */
@Service
public class ScraperService {

    // Free AI tiers have limits, so we cap the text we send (about 10k tokens).
    private static final int MAX_CHARS = 40_000;
    // Less than this usually means the page needs JavaScript or is blocked.
    private static final int MIN_CHARS = 200;

    /** Download a web page and return its cleaned text. */
    public String fetchAndClean(String rawUrl) {
        URI uri = validateUrl(rawUrl);
        try {
            Document doc = Jsoup.connect(uri.toString())
                    .userAgent("Mozilla/5.0 (compatible; TCScanner/1.0)")
                    .timeout(10_000)
                    .followRedirects(true)
                    .maxBodySize(3 * 1024 * 1024)
                    .get();

            // Remove parts that are never legal text
            doc.select("script, style, noscript, svg, iframe, nav, footer").remove();

            return finish(doc.body().text());

        } catch (HttpStatusException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "The website refused our request (HTTP " + e.getStatusCode() + "). "
                            + "Many sites block bots. Open the page, copy the text, and use the \"Paste text\" tab.");
        } catch (UnsupportedMimeTypeException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "That link isn't a normal web page (maybe a PDF). Copy the text and paste it instead.");
        } catch (SocketTimeoutException e) {
            throw new ApiException(HttpStatus.GATEWAY_TIMEOUT, "The website took too long to respond.");
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Couldn't download that page: " + e.getMessage());
        }
    }

    /** Clean text the user pasted directly. */
    public String cleanPastedText(String text) {
        return finish(text);
    }

    private String finish(String text) {
        String cleaned = text.replaceAll("\\s+", " ").trim();
        if (cleaned.length() < MIN_CHARS) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Not enough readable text found. The page may load its content with JavaScript "
                            + "or block bots. Try pasting the text instead.");
        }
        if (cleaned.length() > MAX_CHARS) {
            cleaned = cleaned.substring(0, MAX_CHARS); // keep the first part
        }
        return cleaned;
    }

    private URI validateUrl(String rawUrl) {
        String url = rawUrl.trim();
        if (!url.contains("://")) {
            url = "https://" + url; // be forgiving: "example.com/terms" works
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That doesn't look like a valid URL.");
        }
        String scheme = uri.getScheme();
        if (uri.getHost() == null || scheme == null
                || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter a valid http or https URL.");
        }
        // Block localhost / private network addresses (SSRF protection)
        try {
            for (InetAddress addr : InetAddress.getAllByName(uri.getHost())) {
                if (addr.isAnyLocalAddress() || addr.isLoopbackAddress()
                        || addr.isSiteLocalAddress() || addr.isLinkLocalAddress()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "That address isn't allowed.");
                }
            }
        } catch (UnknownHostException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "We couldn't find that website. Check the URL.");
        }
        return uri;
    }
}
