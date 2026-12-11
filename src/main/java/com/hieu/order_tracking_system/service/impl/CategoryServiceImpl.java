package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.CategoryRequest;
import com.hieu.order_tracking_system.dto.response.CategoryResponse;
import com.hieu.order_tracking_system.dto.response.CategoryTreeResponse;
import com.hieu.order_tracking_system.dto.response.CloudinaryUploadResult;
import com.hieu.order_tracking_system.entity.Category;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.CategoryMapper;
import com.hieu.order_tracking_system.repository.CategoryRepository;
import com.hieu.order_tracking_system.repository.ProductRepository;
import com.hieu.order_tracking_system.service.CategoryService;
import com.hieu.order_tracking_system.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private static final String CATEGORY_FOLDER = "categories";

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllActiveWithParent().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryTreeResponse> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findAllActiveWithParent();

        Map<String, CategoryTreeResponse> nodeMap = new LinkedHashMap<>();
        for (Category category : allCategories) {
            nodeMap.put(category.getId(), categoryMapper.toTreeResponse(category));
        }

        List<CategoryTreeResponse> roots = new ArrayList<>();
        for (CategoryTreeResponse node : nodeMap.values()) {
            if (node.getParentId() == null || !nodeMap.containsKey(node.getParentId())) {
                roots.add(node);
            } else {
                nodeMap.get(node.getParentId()).getChildren().add(node);
            }
        }
        return roots;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(String id) {
        Category category = categoryRepository.findActiveByIdWithParent(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String normalizedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndDeletedFalse(normalizedName)) {
            throw new ApplicationException(ErrorCode.DATA_INTEGRITY_VIOLATION, "Tên danh mục đã tồn tại");
        }

        Category parent = resolveParent(request.getParentId(), null);

        Category category = Category.builder()
                .name(normalizedName)
                .parent(parent)
                .build();

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(String id, CategoryRequest request) {
        Category category = categoryRepository.findActiveByIdWithParent(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));

        String normalizedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNotAndDeletedFalse(normalizedName, id)) {
            throw new ApplicationException(ErrorCode.DATA_INTEGRITY_VIOLATION, "Tên danh mục đã tồn tại");
        }

        Category parent = resolveParent(request.getParentId(), id);

        category.setName(normalizedName);
        category.setParent(parent);

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse uploadCategoryImage(String id, MultipartFile file) {
        Category category = categoryRepository.findActiveByIdWithParent(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));

        String oldPublicId = category.getImagePublicId();
        CloudinaryUploadResult uploadResult = cloudinaryService.uploadImage(file, CATEGORY_FOLDER);

        try {
            category.setImageUrl(uploadResult.url());
            category.setImagePublicId(uploadResult.publicId());
            Category saved = categoryRepository.save(category);

            if (StringUtils.hasText(oldPublicId)) {
                cloudinaryService.deleteImage(oldPublicId);
            }
            return categoryMapper.toResponse(saved);
        } catch (RuntimeException ex) {
            cloudinaryService.deleteImage(uploadResult.publicId());
            throw ex;
        }
    }

    @Override
    @Transactional
    public CategoryResponse deleteCategoryImage(String id) {
        Category category = categoryRepository.findActiveByIdWithParent(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));

        String oldPublicId = category.getImagePublicId();
        category.setImageUrl(null);
        category.setImagePublicId(null);
        Category saved = categoryRepository.save(category);

        if (StringUtils.hasText(oldPublicId)) {
            cloudinaryService.deleteImage(oldPublicId);
        }
        return categoryMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCategory(String id) {
        Category category = categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));

        if (categoryRepository.existsByParentIdAndDeletedFalse(id)) {
            throw new ApplicationException(
                    ErrorCode.DATA_INTEGRITY_VIOLATION,
                    "Không thể xóa danh mục đang chứa danh mục con"
            );
        }
        if (productRepository.existsByCategoryIdAndDeletedFalse(id)) {
            throw new ApplicationException(
                    ErrorCode.DATA_INTEGRITY_VIOLATION,
                    "Không thể xóa danh mục đang có sản phẩm hoạt động"
            );
        }

        category.setDeleted(true);
        categoryRepository.save(category);
    }

    /**
     * Xác thực danh mục cha và chặn vòng lặp (A -> B -> A hoặc A -> A)
     */
    private Category resolveParent(String parentId, String currentCategoryId) {
        if (!StringUtils.hasText(parentId)) {
            return null;
        }
        if (parentId.equals(currentCategoryId)) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Danh mục không thể tự làm danh mục cha của chính nó"
            );
        }

        Category parent = categoryRepository.findActiveByIdWithParent(parentId)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy danh mục cha"
                ));

        // Duyệt ngược chuỗi tổ tiên để phát hiện vòng lặp nếu đang cập nhật
        if (currentCategoryId != null) {
            Set<String> visited = new HashSet<>();
            Category cursor = parent;
            while (cursor != null && visited.add(cursor.getId())) {
                if (currentCategoryId.equals(cursor.getId())) {
                    throw new ApplicationException(
                            ErrorCode.VALIDATION_FAILED,
                            "Không thể chọn danh mục con làm danh mục cha (lỗi vòng lặp phân cấp)"
                    );
                }
                cursor = cursor.getParent() != null
                        ? categoryRepository.findByIdAndDeletedFalse(cursor.getParent().getId()).orElse(null)
                        : null;
            }
        }
        return parent;
    }
}