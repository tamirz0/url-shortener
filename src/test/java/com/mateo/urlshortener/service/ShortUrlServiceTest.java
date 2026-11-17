package com.mateo.urlshortener.service;

import com.mateo.urlshortener.model.entity.ShortUrl;
import com.mateo.urlshortener.repository.ShortUrlRepository;
import com.mateo.urlshortener.util.TokenGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class ShortUrlServiceTest {

    @InjectMocks
    private ShortUrlServiceImpl shortUrlService;

    @Mock
    private ShortUrlRepository shortUrlRepository;

    @Mock
    private TokenGenerator tokenGenerator;

    @Mock
    private ShortUrlAccessUpdater shortUrlAccessUpdater;

    private final String defaultShortCode = "gog999";

    @Test
    void createShortUrl_whenValidUrl_shouldCreateShortUrl() {
        ShortUrl shortUrl = getMockedShortUrl();
        mockTokenGenerator();
        Mockito.when(shortUrlRepository.save(Mockito.any())).thenReturn(shortUrl);

        String defaultUrl = "https://google.com";
        ShortUrl result = shortUrlService.createShortUrl(defaultUrl);
        assertThat(result.url()).isEqualTo(defaultUrl);
    }

    @Test
    void createShortUrl_whenInvalidUrl_shouldThrowIllegalArgumentException() {
        String invalidUrl = "invalid-url";

        assertThatThrownBy(() -> shortUrlService.createShortUrl(invalidUrl))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid Url");
    }

    @Test
    void getShortUrl_whenShortCodeExists_shouldReturnShortUrl() {
        ShortUrl shortUrl = getMockedShortUrl();
        Mockito.when(shortUrlRepository.findByShortCode(defaultShortCode)).thenReturn(Optional.of(shortUrl));
        Mockito.doNothing().when(shortUrlAccessUpdater).updateLastAccessedAt(Mockito.any());

        ShortUrl result = shortUrlService.getShortUrl(defaultShortCode).orElse(null);
        assertThat(result).isNotNull().isEqualTo(shortUrl);
    }

    @Test
    void getShortUrl_whenShortCodeDoesNotExist_shouldReturnEmptyOptional() {
        Mockito.when(shortUrlRepository.findByShortCode(defaultShortCode)).thenReturn(Optional.empty());

        Optional<ShortUrl> result = shortUrlService.getShortUrl(defaultShortCode);
        assertThat(result).isEmpty();
    }

    @Test
    void deleteShortUrl_whenShortCodeExists_shouldDeleteShortUrl() {
        ShortUrl shortUrl = getMockedShortUrl();
        Mockito.when(shortUrlRepository.findByShortCode(defaultShortCode)).thenReturn(Optional.of(shortUrl));

        shortUrlService.deleteShortUrl(defaultShortCode);
        Mockito.verify(shortUrlRepository, Mockito.times(1)).delete(shortUrl);
    }

    @Test
    void deleteShortUrl_whenShortCodeDoesNotExist_shouldThrowIllegalArgumentException() {
        Mockito.when(shortUrlRepository.findByShortCode(defaultShortCode)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shortUrlService.deleteShortUrl(defaultShortCode))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Short URL not found");
    }

    @Test
    void getAllShortUrls_whenMultipleShortUrls_shouldReturnPagedResponse() {
        List<ShortUrl> shortUrls = getMockedShortUrlList();
        Pageable pageable = Pageable.ofSize(4);

        Mockito.when(shortUrlRepository.findAll(pageable)).thenReturn(
                new PageImpl<>(shortUrls.subList(0, 4), pageable, shortUrls.size())
        );

        var result = shortUrlService.getAllShortUrls(pageable);
        assertThat(result).isNotNull();
        assertThat(result.data()).isEqualTo(shortUrls.subList(0, 4));
        assertThat(result.meta().totalElements()).isEqualTo(shortUrls.size());
        assertThat(result.meta().totalPages()).isEqualTo(2);
        assertThat(result.meta().page()).isEqualTo(0);
    }

    @Test
    void getAllShortUrls_whenNoShortUrls_shouldReturnEmptyPagedResponse() {
        Pageable pageable = Pageable.ofSize(4);

        Mockito.when(shortUrlRepository.findAll(pageable)).thenReturn(
                new PageImpl<>(List.of(), pageable, 0)
        );

        var result = shortUrlService.getAllShortUrls(pageable);
        assertThat(result).isNotNull();
        assertThat(result.data()).isEmpty();
        assertThat(result.meta().totalElements()).isEqualTo(0);
        assertThat(result.meta().totalPages()).isEqualTo(0);
        assertThat(result.meta().page()).isEqualTo(0);
    }

    private List<ShortUrl> getMockedShortUrlList() {
        return List.of(
                new ShortUrl(null, "https://google.com", "gog999", null, null),
                new ShortUrl(null, "https://example.com", "exm123", null, null),
                new ShortUrl(null, "https://openai.com", "opn456", null, null),
                new ShortUrl(null, "https://github.com", "ghb789", null, null),
                new ShortUrl(null, "https://stackoverflow.com", "stf012", null, null),
                new ShortUrl(null, "https://miel.unlam.edu.ar", "miel345", null, null)
        );
    }

    private ShortUrl getMockedShortUrl() {
        return new ShortUrl(null, "https://google.com", defaultShortCode, null, null);
    }

    private void mockTokenGenerator() {
        Mockito.when(tokenGenerator.generate()).thenReturn("gog999");
    }
}
