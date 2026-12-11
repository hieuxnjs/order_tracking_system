package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.CategoryRequest;
import com.hieu.order_tracking_system.dto.response.CategoryResponse;
import com.hieu.order_tracking_system.dto.response.CategoryTreeResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllCategories();
    List<CategoryTreeResponse> getCategoryTree();
    CategoryResponse getCategoryById(String id);
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse updateCategory(String id, CategoryRequest request);
    CategoryResponse uploadCategoryImage(String id, MultipartFile file);
    CategoryResponse deleteCategoryImage(String id);
    void deleteCategory(String id);
}
