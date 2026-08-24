package com.example.shortener.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "urls", indexes = {
    @Index(name = "idx_alias", columnList = "alias") // Speeds up DB lookups
})
public class UrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 2048)
    private String originalUrl;
    
    @Column(nullable = false, unique = true, length = 7)
    private String alias;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOriginalUrl() { return originalUrl; }
    public void setOriginalUrl(String originalUrl) { this.originalUrl = originalUrl; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
}