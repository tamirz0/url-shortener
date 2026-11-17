package com.mateo.urlshortener.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("SHORT_URL")
public record ShortUrl
        (@Id Long id,
         String url,
         String shortCode,
         LocalDateTime createdAt,
         LocalDateTime lastAccessedAt) {
}
