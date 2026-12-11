// service/impl/ProductVariantServiceImpl.java
package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.AdjustStockRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantCreateRequest;
import com.hieu.order_tracking_system.dto.request.ProductVariantUpdateRequest;
import com.hieu.order_tracking_system.dto.response.CloudinaryUploadResult;
import com.hieu.order_tracking_system.dto.response.ProductVariantResponse;
import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ProductVariantMapper;
import com.hieu.order_tracking_system.repository.ProductRepository;
import com.hieu.order_tracking_system.repository.ProductVariantRepository;
import com.hieu.order_tracking_system.service.CloudinaryService;
import com.hieu.order_tracking_system.service.ProductVariantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductVariantServiceImpl implements ProductVariantService {

    private static final String VARIANT_FOLDER = "variants";

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductVariantMapper productVariantMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public List<ProductVariantResponse> getVariantsByProductId(String productId) {
        if (productRepository.findByIdAndDeletedFalse(productId).isEmpty()) {
            throw new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm");
        }
        return productVariantRepository.findActiveByProductIdWithProduct(productId).stream()
                .map(productVariantMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductVariantResponse getVariantById(String variantId) {
        ProductVariant variant = productVariantRepository.findActiveByIdWithProduct(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));
        return productVariantMapper.toResponse(variant);
    }

    @Override
    @Transactional
    public ProductVariantResponse createVariant(String productId, ProductVariantCreateRequest request) {
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy sản phẩm"));

        String normalizedSku = request.getSku().trim().toUpperCase();
        if (productVariantRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new ApplicationException(ErrorCode.SKU_ALREADY_EXISTS, "Mã SKU '" + normalizedSku + "' đã tồn tại");
        }

        ProductVariant variant = productVariantMapper.toEntity(request);
        variant.setProduct(product);

        return productVariantMapper.toResponse(productVariantRepository.save(variant));
    }

    @Override
    @Transactional
    public ProductVariantResponse updateVariant(String variantId, ProductVariantUpdateRequest request) {
        ProductVariant variant = productVariantRepository.findActiveByIdWithProduct(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));

        String normalizedSku = request.getSku().trim().toUpperCase();
        if (productVariantRepository.existsBySkuIgnoreCaseAndIdNot(normalizedSku, variantId)) {
            throw new ApplicationException(ErrorCode.SKU_ALREADY_EXISTS, "Mã SKU '" + normalizedSku + "' đã tồn tại");
        }

        productVariantMapper.updateEntity(variant, request);
        return productVariantMapper.toResponse(productVariantRepository.save(variant));
    }

    /**
     * Điều chỉnh tồn kho với Pessimistic Lock (SELECT ... FOR UPDATE)
     * nhằm đồng bộ tuyệt đối với luồng trừ kho khi người mua đặt đơn song song.
     */
    @Override
    @Transactional
    public ProductVariantResponse adjustStock(String variantId, AdjustStockRequest request) {
        ProductVariant variant = productVariantRepository.findActiveByIdForUpdate(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));

        int newStock = variant.getQuantityInStock() + request.getDelta();
        if (newStock < 0) {
            throw new ApplicationException(
                    ErrorCode.OUT_OF_STOCK,
                    "Số lượng tồn kho sau khi điều chỉnh không được âm (hiện tại còn " + variant.getQuantityInStock() + ")"
            );
        }

        variant.setQuantityInStock(newStock);
        return productVariantMapper.toResponse(productVariantRepository.save(variant));
    }

    @Override
    @Transactional
    public ProductVariantResponse uploadVariantImage(String variantId, MultipartFile file) {
        ProductVariant variant = productVariantRepository.findActiveByIdWithProduct(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));

        String oldPublicId = variant.getImagePublicId();
        CloudinaryUploadResult uploadResult = cloudinaryService.uploadImage(file, VARIANT_FOLDER);

        try {
            variant.setImageUrl(uploadResult.url());
            variant.setImagePublicId(uploadResult.publicId());
            ProductVariant saved = productVariantRepository.save(variant);

            if (StringUtils.hasText(oldPublicId)) {
                cloudinaryService.deleteImage(oldPublicId);
            }
            return productVariantMapper.toResponse(saved);
        } catch (RuntimeException ex) {
            cloudinaryService.deleteImage(uploadResult.publicId());
            throw ex;
        }
    }

    @Override
    @Transactional
    public ProductVariantResponse deleteVariantImage(String variantId) {
        ProductVariant variant = productVariantRepository.findActiveByIdWithProduct(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));

        String oldPublicId = variant.getImagePublicId();
        variant.setImageUrl(null);
        variant.setImagePublicId(null);
        ProductVariant saved = productVariantRepository.save(variant);

        if (StringUtils.hasText(oldPublicId)) {
            cloudinaryService.deleteImage(oldPublicId);
        }
        return productVariantMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteVariant(String variantId) {
        ProductVariant variant = productVariantRepository.findActiveByIdWithProduct(variantId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy biến thể sản phẩm"));

        variant.setDeleted(true);
        productVariantRepository.save(variant);
    }
}