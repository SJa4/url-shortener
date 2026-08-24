package com.example.shortener.service;

import com.example.shortener.domain.UrlEntity;
import com.example.shortener.repository.UrlRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class RedirectService {
    private final UrlRepository repository;

    public RedirectService(UrlRepository repository) {
        this.repository = repository;
    }

    // The 'urls' cache name aligns with our RedisConfig setup
    @Cacheable(value = "urls", key = "#alias", unless = "#result == null")
    public String getOriginalUrl(String alias) {
        return repository.findByAlias(alias)
                .map(UrlEntity::getOriginalUrl)
                .orElse(null);
    }
}