package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepo extends JpaRepository<Category,String> {
    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL AND c.deleted = false")
    List<Category> findRootCategories();
}
