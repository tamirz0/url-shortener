package com.mateo.urlshortener.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ShortUrlAccessUpdater {
    private final JdbcTemplate jdbcTemplate;

    public ShortUrlAccessUpdater(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Async
    public void updateLastAccessedAt(Long id) {
        jdbcTemplate.update("""
                    UPDATE short_url
                    SET last_accessed_at = NOW()
                    WHERE id = ?
                """, id);
    }
}
