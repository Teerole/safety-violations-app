package com.osd.safety.repository;

import com.osd.safety.entity.Checklist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChecklistRepository extends JpaRepository<Checklist, Long> {

    List<Checklist> findByIsTemplateTrue();

    Page<Checklist> findByCreatedByIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Checklist> findByIsTemplateTrueOrderByCreatedAtDesc(Pageable pageable);
}
