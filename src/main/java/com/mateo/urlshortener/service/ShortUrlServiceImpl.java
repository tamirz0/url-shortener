package com.mateo.urlshortener.service;

import com.mateo.urlshortener.mapper.PagedResponseMapper;
import com.mateo.urlshortener.model.dto.PagedResponse;
import com.mateo.urlshortener.model.entity.ShortUrl;
import com.mateo.urlshortener.repository.ShortUrlRepository;
import com.mateo.urlshortener.util.TokenGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
class ShortUrlServiceImpl implements ShortUrlService {

    private final ShortUrlRepository shortUrlRepository;
    private final TokenGenerator tokenGenerator;
    private final ShortUrlAccessUpdater shortUrlAccessUpdater;


    public ShortUrlServiceImpl(ShortUrlRepository shortUrlRepository, TokenGenerator tokenGenerator, ShortUrlAccessUpdater shortUrlAccessUpdater) {
        this.shortUrlRepository = shortUrlRepository;
        this.tokenGenerator = tokenGenerator;
        this.shortUrlAccessUpdater = shortUrlAccessUpdater;
    }

    @Override
    public Optional<ShortUrl> getShortUrl(String shortCode) {
        var optionalShortUrl = shortUrlRepository.findByShortCode(shortCode);
        optionalShortUrl.ifPresent(s -> shortUrlAccessUpdater.updateLastAccessedAt(s.id()));
        return optionalShortUrl;
    }

    @Override
    public ShortUrl createShortUrl(String url) {
        String cleanedUrl = cleanUrl(url); // Throws IllegalArgumentException if invalid
        String shortCode = tokenGenerator.generate();
        ShortUrl shortUrl = new ShortUrl(null, cleanedUrl, shortCode, LocalDateTime.now(), null);

        return shortUrlRepository.save(shortUrl);
    }

    @Override
    public void deleteShortUrl(String shortCode) {
        Optional<ShortUrl> shortUrlOptional = shortUrlRepository.findByShortCode(shortCode);
        if (shortUrlOptional.isPresent()) {
            shortUrlRepository.delete(shortUrlOptional.get());
        } else {
            throw new IllegalArgumentException("Short URL not found");
        }
    }

    @Override
    public PagedResponse<ShortUrl> getAllShortUrls(Pageable pageable) {
        Page<ShortUrl> page = shortUrlRepository.findAll(pageable);
        return PagedResponseMapper.toPagedResponse(page);
    }

    //TODO: Mejorar la validación y limpieza de la URL
    String cleanUrl(String url) {
        if (url.isEmpty() || !url.matches("^(http|https)://.*$")) {
            throw new IllegalArgumentException("Invalid Url");
        }
        return url.trim().strip();
    }

}
