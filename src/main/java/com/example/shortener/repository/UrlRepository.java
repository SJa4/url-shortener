package com.example.shortener.repository;

import com.example.shortener.domain.UrlEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
    Optional<UrlEntity> findByAlias(String alias);
    boolean existsByAlias(String alias);
}