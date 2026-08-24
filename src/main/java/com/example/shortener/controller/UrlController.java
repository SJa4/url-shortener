package com.example.shortener.controller;

import com.example.shortener.domain.UrlRequest;
import com.example.shortener.service.RedirectService;
import com.example.shortener.service.UrlShortenerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
public class UrlController {
    private final UrlShortenerService shortenerService;
    private final RedirectService redirectService;

    public UrlController(UrlShortenerService shortenerService, RedirectService redirectService) {
        this.shortenerService = shortenerService;
        this.redirectService = redirectService;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<Map<String, String>> shortenUrl(@RequestBody UrlRequest request) {
        String alias = shortenerService.shorten(request.url());
        String shortUrl = "http://localhost:8080/" + alias;
        return ResponseEntity.ok(Map.of("shortUrl", shortUrl));
    }

    @GetMapping("/{alias}")
    public ResponseEntity<Void> redirect(@PathVariable String alias) {
        String originalUrl = redirectService.getOriginalUrl(alias);
        if (originalUrl == null) {
            return ResponseEntity.notFound().build();
        }
        // HTTP 302 Redirect
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}