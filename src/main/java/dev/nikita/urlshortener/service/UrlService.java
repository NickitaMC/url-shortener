package dev.nikita.urlshortener.service;

import dev.nikita.urlshortener.entity.Url;
import dev.nikita.urlshortener.exception.UrlNotFoundException;
import dev.nikita.urlshortener.repository.UrlRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    public Url createShortUrl(String originalUrl) {
        Url url = new Url();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(generateShortUrl());

        return urlRepository.save(url);
    }

    public Url getAndIncrementClick(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL not found: " + shortCode));

        url.setClickCount(url.getClickCount() + 1);
        return urlRepository.save(url);

    }

    public Url getById(Long id) {
        return urlRepository.findById(id).
                orElseThrow(() -> new UrlNotFoundException("URL not found: " + id));
    }

    public void deleteById(Long id) {

        if (!urlRepository.existsById(id)) {
            throw new UrlNotFoundException(
                    "URL not found: " + id
            );
        }

        urlRepository.deleteById(id);
    }

    private String generateShortUrl() {
        return UUID.randomUUID()
                .toString().replace("-", "")
                .substring(0, 6);
    }


}
