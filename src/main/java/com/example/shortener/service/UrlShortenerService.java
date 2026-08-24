package com.example.shortener.service;

import com.example.shortener.domain.UrlEntity;
import com.example.shortener.repository.UrlRepository;
import org.springframework.stereotype.Service;
import java.math.BigInteger;
import java.security.MessageDigest;

@Service
public class UrlShortenerService {
    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final UrlRepository repository;

    public UrlShortenerService(UrlRepository repository) {
        this.repository = repository;
    }

    public String shorten(String originalUrl) {
        String hash = generateMD5Hash(originalUrl);
        String alias = encodeToBase62(hash).substring(0, 7);
        
        int salt = 0;
        // Collision resolution
        while (repository.existsByAlias(alias)) {
            hash = generateMD5Hash(originalUrl + salt++);
            alias = encodeToBase62(hash).substring(0, 7);
        }
        
        UrlEntity entity = new UrlEntity();
        entity.setOriginalUrl(originalUrl);
        entity.setAlias(alias);
        repository.save(entity);
        
        return alias;
    }

    private String encodeToBase62(String hexHash) {
        BigInteger number = new BigInteger(hexHash, 16);
        StringBuilder base62 = new StringBuilder();
        while (number.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divmod = number.divideAndRemainder(BigInteger.valueOf(62));
            base62.insert(0, BASE62.charAt(divmod[1].intValue()));
            number = divmod[0];
        }
        // Pad with zeros if the hash results in a short string
        while (base62.length() < 7) {
            base62.insert(0, '0');
        }
        return base62.toString();
    }

    private String generateMD5Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
            return new BigInteger(1, digest).toString(16);
        } catch (Exception e) {
            throw new RuntimeException("MD5 failed", e);
        }
    }
}