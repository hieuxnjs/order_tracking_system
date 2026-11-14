package com.hieu.order_tracking_system.service.impl;


import com.hieu.order_tracking_system.dto.response.CategoryStorefrontRes;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductStorefrontRes;
import com.hieu.order_tracking_system.entity.Category;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.mapper.StorefrontMapper;
import com.hieu.order_tracking_system.respository.CategoryRepo;
import com.hieu.order_tracking_system.respository.ProductVariantRepo;
import com.hieu.order_tracking_system.service.StorefrontService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StorefrontServiceImpl implements StorefrontService  {
    private final CategoryRepo categoryRepo;
    private final ProductVariantRepo variantRepo;
    private final StorefrontMapper mapper;

    @Override
    public List<CategoryStorefrontRes> getFeaturedCategories() {
        List<Category> rootCategories = categoryRepo.findRootCategories();
        return mapper.toCategoryResList(rootCategories);
    }

    @Override
    public PageResponse<ProductStorefrontRes> getFeaturedProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductVariant> variantPage = variantRepo.findFeaturedVariants(pageable);

        List<ProductStorefrontRes> dtoList = mapper.toProductResList(variantPage.getContent());

        PageResponse<ProductStorefrontRes> response = new PageResponse<>();
        response.setItems(dtoList);
        response.setCurrentPage(variantPage.getNumber());
        response.setTotalPages(variantPage.getTotalPages());
        response.setTotalElements(variantPage.getTotalElements());
        response.setHasNext(variantPage.hasNext());

        return response;
    }

    @Override
    public PageResponse<ProductStorefrontRes> searchProducts(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductVariant> variantPage = variantRepo.searchVariantsForStorefront(keyword, pageable);

        List<ProductStorefrontRes> dtoList = mapper.toProductResList(variantPage.getContent());

        PageResponse<ProductStorefrontRes> response = new PageResponse<>();
        response.setItems(dtoList);
        response.setCurrentPage(variantPage.getNumber());
        response.setTotalPages(variantPage.getTotalPages());
        response.setTotalElements(variantPage.getTotalElements());
        response.setHasNext(variantPage.hasNext());

        return response;
    }
}
