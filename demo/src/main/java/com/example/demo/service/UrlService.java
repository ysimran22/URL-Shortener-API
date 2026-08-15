package com.example.demo.service;

import java.time.LocalDateTime;

import org.apache.commons.validator.routines.UrlValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ShortenRequest;
import com.example.demo.dto.UrlResponse;
import com.example.demo.entity.Url;
import com.example.demo.repository.UrlRepository;
import com.example.demo.utils.Base62Encoder;

@Service
public class UrlService {
    
    private final UrlRepository urlRepository;
    private final Base62Encoder base62Encoder;
    private final UrlValidator urlValidator;

    @Value("${app.base-url:http://localhost:8080/}")
    private String baseUrl;

    @Autowired
    public UrlService(UrlRepository urlRepository, Base62Encoder base62Encoder) {
        this.urlRepository = urlRepository;
        this.base62Encoder = base62Encoder;

        this.urlValidator = new UrlValidator(new String[]{"http", "https"});
    }

    public UrlService(Base62Encoder base62Encoder, UrlRepository urlRepository, UrlValidator urlValidator) {
        this.base62Encoder = base62Encoder;
        this.urlRepository = urlRepository;
        this.urlValidator = urlValidator;
    }

    @Transactional
    public UrlResponse shortenUrl(ShortenRequest request) {
        Url url = new Url();
        url.setOriginalUrl(request.getOriginalUrl());
        url.setCreatedAt(LocalDateTime.now());
        url.setClickCount(0L);

        // 1. Save initial entity to generate the auto-increment ID
        Url savedUrl = urlRepository.save(url);

        // 2. Generate shortCode using the DB ID
        String shortCode = base62Encoder.encode(savedUrl.getId());

        // 3. Set shortCode on the entity and persist update
        savedUrl.setShortCode(shortCode);
        urlRepository.save(savedUrl);

        // 4. Construct response with valid shortCode
        String baseUrl = "http://localhost:8080/";
        return new UrlResponse(
            savedUrl.getShortCode(),
            baseUrl + savedUrl.getShortCode(),
            savedUrl.getOriginalUrl(),
            savedUrl.getClickCount(),
            savedUrl.getCreatedAt()
        );
    }

    @Transactional
    public String getOriginalUrlAndTrackClick(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                  .orElseThrow(() -> new RuntimeException("Short URL not found for code: " + shortCode));

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("This short link has expired.");
        }

        urlRepository.incrementClickCount(url.getId());

        return url.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlStats(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                  .orElseThrow(() -> new RuntimeException("Short URL not found for code: " + shortCode));

        return mapToResponse(url);
    }

    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + url.getShortCode())
                .originalUrl(url.getOriginalUrl())
                .clickCount(url.getClickCount())
                .createdAt(url.getCreatedAt())
                .build();
    }
}
