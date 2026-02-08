package com.osd.safety.controller;

import com.osd.safety.dto.news.CreateNewsRequest;
import com.osd.safety.dto.news.NewsDto;
import com.osd.safety.security.CurrentUser;
import com.osd.safety.security.UserPrincipal;
import com.osd.safety.service.NewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для работы с новостями
 */
@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
@Tag(name = "Новости", description = "API для работы с новостями")
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    @Operation(summary = "Получить опубликованные новости")
    public ResponseEntity<Page<NewsDto>> getPublishedNews(Pageable pageable) {
        Page<NewsDto> news = newsService.getPublishedNews(pageable);
        return ResponseEntity.ok(news);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все новости (только админ)")
    public ResponseEntity<Page<NewsDto>> getAllNews(Pageable pageable) {
        Page<NewsDto> news = newsService.getAllNews(pageable);
        return ResponseEntity.ok(news);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить новость по ID")
    public ResponseEntity<NewsDto> getNewsById(@PathVariable Long id) {
        NewsDto news = newsService.getNewsById(id);
        return ResponseEntity.ok(news);
    }

    @GetMapping("/search")
    @Operation(summary = "Поиск новостей")
    public ResponseEntity<Page<NewsDto>> searchNews(
            @RequestParam String query,
            Pageable pageable) {
        Page<NewsDto> news = newsService.searchNews(query, pageable);
        return ResponseEntity.ok(news);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать новость (только админ)")
    public ResponseEntity<NewsDto> createNews(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody CreateNewsRequest request) {
        NewsDto news = newsService.createNews(request, currentUser.getId());
        return new ResponseEntity<>(news, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить новость (только админ)")
    public ResponseEntity<NewsDto> updateNews(
            @PathVariable Long id,
            @Valid @RequestBody CreateNewsRequest request) {
        NewsDto news = newsService.updateNews(id, request);
        return ResponseEntity.ok(news);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Опубликовать новость")
    public ResponseEntity<NewsDto> publishNews(@PathVariable Long id) {
        NewsDto news = newsService.publishNews(id);
        return ResponseEntity.ok(news);
    }

    @PutMapping("/{id}/unpublish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Снять с публикации")
    public ResponseEntity<NewsDto> unpublishNews(@PathVariable Long id) {
        NewsDto news = newsService.unpublishNews(id);
        return ResponseEntity.ok(news);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить новость (только админ)")
    public ResponseEntity<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ResponseEntity.noContent().build();
    }
}
