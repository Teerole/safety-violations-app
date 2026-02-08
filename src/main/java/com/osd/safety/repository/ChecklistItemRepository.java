package com.osd.safety.repository;

import com.osd.safety.entity.ChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Long> {

    List<ChecklistItem> findByChecklistIdOrderBySortOrderAsc(Long checklistId);

    long countByChecklistIdAndIsCompletedTrue(Long checklistId);

    long countByChecklistId(Long checklistId);
}
