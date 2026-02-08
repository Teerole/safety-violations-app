package com.osd.safety.repository;

import com.osd.safety.entity.ReferenceInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferenceInfoRepository extends JpaRepository<ReferenceInfo, Long> {

    Page<ReferenceInfo> findByCategory(String category, Pageable pageable);

    @Query("SELECT DISTINCT r.category FROM ReferenceInfo r WHERE r.category IS NOT NULL")
    List<String> findAllCategories();

    @Query("SELECT r FROM ReferenceInfo r WHERE " +
           "LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(r.content) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<ReferenceInfo> searchReferenceInfo(@Param("search") String search, Pageable pageable);
}
