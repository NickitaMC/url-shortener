package dev.nikita.urlshortener.controller;

import dev.nikita.urlshortener.dto.CreateUrlRequest;
import dev.nikita.urlshortener.dto.UrlResponse;
import dev.nikita.urlshortener.entity.Url;
import dev.nikita.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "URL Management",
        description = "Operations for creating and managing shortened URLs"
)
@RestController
@RequestMapping("/api/urls")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @Operation(
            summary = "Create shortened URL",
            description = "Creates a shortened URL from the provided original URL"
    )
    @PostMapping
    public ResponseEntity<UrlResponse> create(
            @Valid @RequestBody CreateUrlRequest request
    ) {
        Url url = urlService.createShortUrl(request.url());

        UrlResponse response = new UrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                url.getCreatedAt(),
                url.getClickCount()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @Operation(
            summary = "Get URL by ID",
            description = "Returns information about a shortened URL"
    )
    @GetMapping("/{id}")
    public ResponseEntity<UrlResponse> getById(
            @PathVariable Long id
    ) {
        Url url = urlService.getById(id);

        UrlResponse response = new UrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                url.getCreatedAt(),
                url.getClickCount()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "Delete URL",
            description = "Deletes a shortened URL by its ID"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {
        urlService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

}
