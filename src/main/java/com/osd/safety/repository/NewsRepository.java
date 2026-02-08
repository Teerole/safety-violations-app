package com.osd.safety.repository;

import com.osd.safety.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    Page<News> findByIsPublishedTrueOrderByPublishedAtDesc(Pageable pageable);

    Page<News> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT n FROM News n WHERE n.isPublished = true AND " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(n.content) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY n.publishedAt DESC")
    Page<News> searchPublishedNews(@Param("search") String search, Pageable pageable);
}
