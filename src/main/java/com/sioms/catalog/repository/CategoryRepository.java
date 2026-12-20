package com.sioms.catalog.repository;

import com.sioms.catalog.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category , Long > {

    // TODO 1: Check whether category name exists (ignore case)
    Optional<Category> findByNameIgnoreCase(String name);

    // TODO 2: Find category by name (ignore case)
    boolean existsByNameIgnoreCase(String name);

    // TODO 3: Find all active categories
    List<Category> findByActiveTrue();

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Page<Category> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Category> findByActive(Boolean active, Pageable pageable);

    Page<Category> findByNameContainingIgnoreCaseAndActive(String name, Boolean active, Pageable pageable);

}
