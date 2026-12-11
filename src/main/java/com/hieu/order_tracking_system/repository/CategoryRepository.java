package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {

    @Query("""
            SELECT c FROM Category c
            LEFT JOIN FETCH c.parent
            WHERE c.deleted = false
            ORDER BY c.name ASC
            """)
    List<Category> findAllActiveWithParent();

    @Query("""
            SELECT c FROM Category c
            LEFT JOIN FETCH c.parent
            WHERE c.id = :id AND c.deleted = false
            """)
    Optional<Category> findActiveByIdWithParent(@Param("id") String id);

    Optional<Category> findByIdAndDeletedFalse(String id);

    boolean existsByParentIdAndDeletedFalse(String parentId);

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);

    boolean existsByNameIgnoreCaseAndIdNotAndDeletedFalse(String name, String id);
}