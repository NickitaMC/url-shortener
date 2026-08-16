package dev.nikita.urlshortener.service;

import dev.nikita.urlshortener.entity.Url;
import dev.nikita.urlshortener.exception.UrlNotFoundException;
import dev.nikita.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @InjectMocks
    private UrlService urlService;

    @Test
    void shouldCreateShortUrl() {
        Url savedUrl = new Url();
        savedUrl.setId(1L);
        savedUrl.setOriginalUrl("https://github.com");
        savedUrl.setShortCode("abc123");

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url result = urlService.createShortUrl("https://github.com");

        assertEquals("https://github.com", result.getOriginalUrl());
        assertNotNull(result.getShortCode());
        assertEquals(6, result.getShortCode().length());

        verify(urlRepository).save(any(Url.class));

    }

    @Test
    void shouldThrowExceptionWhenUrlNotFound(){
        when(urlRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class,
                () -> urlService.getById(999L));
    }

    @Test
    void shouldIncrementClickCount() {
        Url url = new Url();
        url.setId(1L);
        url.setOriginalUrl("https://github.com");
        url.setShortCode("abc123");
        url.setClickCount(0);

        when(urlRepository.findByShortCode("abc123"))
                .thenReturn(Optional.of(url));

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url result = urlService.getAndIncrementClick("abc123");

        assertEquals(1, result.getClickCount());

        verify(urlRepository).findByShortCode("abc123");
        verify(urlRepository).save(url);

    }

    @Test
    void shouldDeleteUrl() {
        Long id = 1L;

        when(urlRepository.existsById(id))
                .thenReturn(true);

        urlService.deleteById(id);

        verify(urlRepository).existsById(id);
        verify(urlRepository).deleteById(id);
    }


    @Test
    void shouldThrowExceptionWhenDeletingNonExistingUrl() {
        Long id = 999L;

        when(urlRepository.existsById(id))
                .thenReturn(false);

        assertThrows(
                UrlNotFoundException.class,
                () -> urlService.deleteById(id)
        );

        verify(urlRepository, never()).deleteById(id);
    }

}
