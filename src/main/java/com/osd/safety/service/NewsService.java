package com.osd.safety.service;

import com.osd.safety.dto.news.CreateNewsRequest;
import com.osd.safety.dto.news.NewsDto;
import com.osd.safety.entity.News;
import com.osd.safety.entity.User;
import com.osd.safety.exception.ResourceNotFoundException;
import com.osd.safety.repository.NewsRepository;
import com.osd.safety.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис для работы с новостями
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NewsService {

    private final NewsRepository newsRepository;
    private final UserRepository userRepository;

    public Page<NewsDto> getPublishedNews(Pageable pageable) {
        return newsRepository.findByIsPublishedTrueOrderByPublishedAtDesc(pageable)
                .map(this::mapToDto);
    }

    public Page<NewsDto> getAllNews(Pageable pageable) {
        return newsRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::mapToDto);
    }

    public NewsDto getNewsById(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость", "id", id));
        return mapToDto(news);
    }

    public Page<NewsDto> searchNews(String search, Pageable pageable) {
        return newsRepository.searchPublishedNews(search, pageable)
                .map(this::mapToDto);
    }

    @Transactional
    public NewsDto createNews(CreateNewsRequest request, Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", "id", authorId));

        News news = News.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .author(author)
                .isPublished(request.getIsPublished() != null ? request.getIsPublished() : false)
                .build();

        if (Boolean.TRUE.equals(news.getIsPublished())) {
            news.publish();
        }

        news = newsRepository.save(news);
        log.info("Создана новость: {}", news.getTitle());
        return mapToDto(news);
    }

    @Transactional
    public NewsDto updateNews(Long id, CreateNewsRequest request) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость", "id", id));

        if (request.getTitle() != null) {
            news.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            news.setContent(request.getContent());
        }
        if (request.getImageUrl() != null) {
            news.setImageUrl(request.getImageUrl());
        }
        if (request.getIsPublished() != null) {
            if (Boolean.TRUE.equals(request.getIsPublished()) && !Boolean.TRUE.equals(news.getIsPublished())) {
                news.publish();
            } else if (Boolean.FALSE.equals(request.getIsPublished())) {
                news.unpublish();
            }
        }

        news = newsRepository.save(news);
        log.info("Обновлена новость: {}", news.getTitle());
        return mapToDto(news);
    }

    @Transactional
    public NewsDto publishNews(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость", "id", id));
        
        news.publish();
        news = newsRepository.save(news);
        log.info("Опубликована новость: {}", news.getTitle());
        return mapToDto(news);
    }

    @Transactional
    public NewsDto unpublishNews(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость", "id", id));
        
        news.unpublish();
        news = newsRepository.save(news);
        log.info("Снята с публикации новость: {}", news.getTitle());
        return mapToDto(news);
    }

    @Transactional
    public void deleteNews(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Новость", "id", id));
        
        newsRepository.delete(news);
        log.info("Удалена новость: {}", news.getTitle());
    }

    private NewsDto mapToDto(News news) {
        return NewsDto.builder()
                .id(news.getId())
                .title(news.getTitle())
                .content(news.getContent())
                .imageUrl(news.getImageUrl())
                .authorId(news.getAuthor() != null ? news.getAuthor().getId() : null)
                .authorName(news.getAuthor() != null ? news.getAuthor().getFullName() : null)
                .isPublished(news.getIsPublished())
                .publishedAt(news.getPublishedAt())
                .createdAt(news.getCreatedAt())
                .build();
    }
}
