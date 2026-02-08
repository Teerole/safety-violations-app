package com.osd.safety.repository;

import com.osd.safety.entity.ViolationCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ViolationCategoryRepository extends JpaRepository<ViolationCategory, Long> {

    Optional<ViolationCategory> findByName(String name);

    boolean existsByName(String name);
}
