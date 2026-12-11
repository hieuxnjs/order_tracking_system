// service/impl/ProductServiceImpl.java
package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.ProductCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductUpdateRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantCreateRequest;
import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.entity.Category;
import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.enums.StockStatus;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ProductMapper;
import com.hieu.order_tracking_system.mapper.ProductVariantMapper;
import com.hieu.order_tracking_system.repository.CategoryRepository;
import com.hieu.order_tracking_system.repository.ProductRepository;
import com.hieu.order_tracking_system.repository.ProductVariantRepository;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.CloudinaryService;
import com.hieu.order_tracking_system.service.ProductService;
import com.hieu.order_tracking_system.service.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final String PRODUCT_FOLDER = "products";

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductVariantMapper productVariantMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> searchProducts(
            String keyword,
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStockOnly,
            Pageable pageable
    ) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Giá tối thiểu (minPrice) không được lớn hơn giá tối đa (maxPrice)"
            );
        }

        Specification<Product> spec = ProductSpecification.filter(
                keyword, categoryId, minPrice, maxPrice, inStockOnly
        );

        // Truy vấn 1: Phân trang Product kèm LEFT JOIN FETCH category (không fetch collection để tránh phân trang trên RAM)
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        if (productPage.isEmpty()) {
            return PageResponse.from(productPage.map(productMapper::toSummaryResponse));
        }

        // Truy vấn 2: Batch lấy toàn bộ active variants của trang hiện tại trong đúng 1 câu SQL (triệt tiêu N+1)
        List<String> productIds = productPage.getContent().stream().map(Product::getId).toList();
        Map<String, List<ProductVariant>> variantsByProductId = productVariantRepository
                .findAllActiveByProductIdIn(productIds)
                .stream()
                .collect(Collectors.groupingBy(pv -> pv.getProduct().getId()));

        Page<ProductSummaryResponse> responsePage = productPage.map(product -> {
            ProductSummaryResponse dto = productMapper.toSummaryResponse(product);
            List<ProductVariant> activeVariants = variantsByProductId.getOrDefault(product.getId(), List.of());
            enrichPricingAndStock(dto, activeVariants);
            return dto;
        });

        return PageResponse.from(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetail(String id) {
        Product product = productRepository.findActiveByIdWithCategoryAndVariants(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));
        return buildDetailResponse(product);
    }

    @Override
    @Transactional
    public ProductDetailResponse createProduct(ProductCreateRequest request) {
        Category category = resolveCategory(request.getCategoryId());

        Product product = productMapper.toEntity(request);
        product.setName(request.getName().trim());
        product.setCategory(category);

        if (!CollectionUtils.isEmpty(request.getVariants())) {
            Set<String> seenSkus = new HashSet<>();
            for (ProductVariantCreateRequest variantReq : request.getVariants()) {
                String normalizedSku = variantReq.getSku().trim().toUpperCase();
                if (!seenSkus.add(normalizedSku)) {
                    throw new ApplicationException(
                            ErrorCode.SKU_ALREADY_EXISTS,
                            "Mã SKU '" + normalizedSku + "' bị trùng lặp trong danh sách gửi lên"
                    );
                }
                if (productVariantRepository.existsBySkuIgnoreCase(normalizedSku)) {
                    throw new ApplicationException(
                            ErrorCode.SKU_ALREADY_EXISTS,
                            "Mã SKU '" + normalizedSku + "' đã tồn tại"
                    );
                }
                ProductVariant variant = productVariantMapper.toEntity(variantReq);
                variant.setProduct(product);
                product.getVariants().add(variant);
            }
        }

        Product saved = productRepository.save(product);
        return buildDetailResponse(saved);
    }

    @Override
    @Transactional
    public ProductDetailResponse updateProduct(String id, ProductUpdateRequest request) {
        Product product = productRepository.findActiveByIdWithCategoryAndVariants(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        Category category = resolveCategory(request.getCategoryId());
        productMapper.updateEntity(product, request);
        product.setName(request.getName().trim());
        product.setCategory(category);

        Product saved = productRepository.save(product);
        return buildDetailResponse(saved);
    }

    @Override
    @Transactional
    public ProductDetailResponse uploadProductImage(String id, MultipartFile file) {
        Product product = productRepository.findActiveByIdWithCategoryAndVariants(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        String oldPublicId = product.getImagePublicId();
        CloudinaryUploadResult uploadResult = cloudinaryService.uploadImage(file, PRODUCT_FOLDER);

        try {
            product.setImageUrl(uploadResult.url());
            product.setImagePublicId(uploadResult.publicId());
            Product saved = productRepository.save(product);

            if (StringUtils.hasText(oldPublicId)) {
                cloudinaryService.deleteImage(oldPublicId);
            }
            return buildDetailResponse(saved);
        } catch (RuntimeException ex) {
            cloudinaryService.deleteImage(uploadResult.publicId());
            throw ex;
        }
    }

    @Override
    @Transactional
    public ProductDetailResponse deleteProductImage(String id) {
        Product product = productRepository.findActiveByIdWithCategoryAndVariants(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        String oldPublicId = product.getImagePublicId();
        product.setImageUrl(null);
        product.setImagePublicId(null);
        Product saved = productRepository.save(product);

        if (StringUtils.hasText(oldPublicId)) {
            cloudinaryService.deleteImage(oldPublicId);
        }
        return buildDetailResponse(saved);
    }

    @Override
    @Transactional
    public void deleteProduct(String id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        product.setDeleted(true);
        productRepository.save(product);

        // Xóa mềm đồng bộ toàn bộ biến thể thuộc sản phẩm này
        productVariantRepository.softDeleteAllByProductId(
                id,
                LocalDateTime.now(),
                SecurityUtils.getCurrentUserEmail()
        );
    }

    private Category resolveCategory(String categoryId) {
        if (!StringUtils.hasText(categoryId)) {
            return null;
        }
        return categoryRepository.findByIdAndDeletedFalse(categoryId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy danh mục"));
    }

    private void enrichPricingAndStock(ProductSummaryResponse dto, List<ProductVariant> activeVariants) {
        if (activeVariants.isEmpty()) {
            dto.setTotalStock(0);
            dto.setVariantCount(0);
            dto.setStockStatus(StockStatus.OUT_OF_STOCK);
            dto.setStockStatusLabel(StockStatus.OUT_OF_STOCK.getLabel());
            return;
        }

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        int totalStock = 0;

        for (ProductVariant pv : activeVariants) {
            if (minPrice == null || pv.getPrice().compareTo(minPrice) < 0) {
                minPrice = pv.getPrice();
            }
            if (maxPrice == null || pv.getPrice().compareTo(maxPrice) > 0) {
                maxPrice = pv.getPrice();
            }
            totalStock += pv.getQuantityInStock();
        }

        StockStatus status = StockStatus.fromStock(totalStock, true);
        dto.setMinPrice(minPrice);
        dto.setMaxPrice(maxPrice);
        dto.setTotalStock(totalStock);
        dto.setVariantCount(activeVariants.size());
        dto.setStockStatus(status);
        dto.setStockStatusLabel(status.getLabel());
    }

    private ProductDetailResponse buildDetailResponse(Product product) {
        ProductDetailResponse response = productMapper.toDetailResponse(product);

        List<ProductVariant> activeVariants = product.getVariants().stream()
                .filter(v -> Boolean.FALSE.equals(v.getDeleted()))
                .sorted(Comparator.comparing(ProductVariant::getPrice))
                .toList();

        List<ProductVariantResponse> variantResponses = activeVariants.stream()
                .map(productVariantMapper::toResponse)
                .toList();

        BigDecimal minPrice = activeVariants.stream().map(ProductVariant::getPrice).min(BigDecimal::compareTo).orElse(null);
        BigDecimal maxPrice = activeVariants.stream().map(ProductVariant::getPrice).max(BigDecimal::compareTo).orElse(null);
        int totalStock = activeVariants.stream().mapToInt(ProductVariant::getQuantityInStock).sum();
        StockStatus status = StockStatus.fromStock(totalStock, true);

        response.setVariants(variantResponses);
        response.setMinPrice(minPrice);
        response.setMaxPrice(maxPrice);
        response.setTotalStock(totalStock);
        response.setStockStatus(status);
        response.setStockStatusLabel(status.getLabel());
        return response;
    }
}