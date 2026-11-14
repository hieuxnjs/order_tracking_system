package com.hieu.order_tracking_system.service.impl;


import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.hieu.order_tracking_system.dto.request.ProductSaveReq;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ProductExport;
import com.hieu.order_tracking_system.dto.response.ProductListRes;
import com.hieu.order_tracking_system.dto.response.ProductStatsRes;
import com.hieu.order_tracking_system.entity.Category;
import com.hieu.order_tracking_system.entity.Inventory;
import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ProductAdminMapper;
import com.hieu.order_tracking_system.respository.CategoryRepo;
import com.hieu.order_tracking_system.respository.InventoryRepo;
import com.hieu.order_tracking_system.respository.ProductRepo;
import com.hieu.order_tracking_system.respository.ProductVariantRepo;
import com.hieu.order_tracking_system.service.ProductService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImp implements ProductService {
    private final ProductVariantRepo variantRepo;
    private final ProductRepo productRepo;
    private final InventoryRepo inventoryRepo;
    private final CategoryRepo categoryRepo;

    private final ProductAdminMapper mapper;
    private final EntityManager entityManager;

    @Override
    public ProductStatsRes getInventoryStats() {
        ProductStatsRes stats = new ProductStatsRes();

        BigDecimal totalVal = variantRepo.sumTotalInventoryValue();
        stats.setTotalInventoryValue(Objects.requireNonNullElse(totalVal, BigDecimal.ZERO));

        stats.setTotalVariants(variantRepo.count());
        stats.setLowStockVariants(variantRepo.countLowStockVariants());

        return stats;
    }

    @Override
    public PageResponse<ProductListRes> getAdminProducts(int page, int size) {

        int pageIndex = (page > 0) ? (page - 1) : 0;
        Pageable pageable = PageRequest.of(pageIndex, size);
        Page<ProductVariant> variantPage = variantRepo.findAllVariantsForAdmin(pageable);

        List<ProductListRes> dtoList = mapper.toListResList(variantPage.getContent());

        PageResponse<ProductListRes> response = new PageResponse<>();
        response.setItems(dtoList);
        response.setCurrentPage(variantPage.getNumber());
        response.setTotalPages(variantPage.getTotalPages());
        response.setTotalElements(variantPage.getTotalElements());
        response.setHasNext(variantPage.hasNext());

        return response;
    }

    @Override
    public ProductListRes getProductDetail(String variantId) {
        Optional<ProductVariant> opt = variantRepo.findByIdWithDetails(variantId);
        if (opt.isEmpty()) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        return mapper.toListRes(opt.get());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductListRes saveProduct(String variantId, ProductSaveReq req) {
        Product product;
        ProductVariant variant;
        Inventory inventory;

        if (req.getProductId() != null && !req.getProductId().isEmpty()) {
            Optional<Product> pOpt = productRepo.findById(req.getProductId());
            if (pOpt.isEmpty()) throw new AppException(ErrorCode.BAD_REQUEST);
            product = pOpt.get();
        } else {
            product = new Product();
            product.setDeleted(false);
        }

        product.setName(req.getProductName());
        product.setDescription(req.getDescription());
        product.setWeightGram(Objects.requireNonNullElse(req.getWeightGram(), 0));

        if (req.getCategoryId() != null) {
            Optional<Category> catOpt = categoryRepo.findById(req.getCategoryId());
            if (catOpt.isPresent()) {
                product.setCategory(catOpt.get());
            }
        }
        product = productRepo.save(product);

        if (variantId != null) {
            Optional<ProductVariant> vOpt = variantRepo.findById(variantId);
            if (vOpt.isEmpty()) throw new AppException(ErrorCode.BAD_REQUEST);
            variant = vOpt.get();
            inventory = variant.getInventory();
        } else {
            variant = new ProductVariant();
            variant.setDeleted(false);
            inventory = new Inventory();
            inventory.setDeleted(false);
        }

        variant.setProduct(product);
        variant.setVariantName(req.getVariantName());
        variant.setSku(req.getSku());
        variant.setPrice(req.getPrice());
        variant = variantRepo.save(variant);

        if (inventory == null) {
            inventory = new Inventory();
            inventory.setDeleted(false);
        }
        inventory.setProductVariant(variant);
        inventory.setQuantityInStock(Objects.requireNonNullElse(req.getQuantityInStock(), 0));
        inventory.setWarehouseLocation(req.getWarehouseLocation());
        inventory = inventoryRepo.save(inventory);

        variant.setInventory(inventory);

        return mapper.toListRes(variant);
    }

    @Override
    @Transactional(readOnly = true)
    public void exportProductsToExcel(HttpServletResponse response) {
        try (ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream(), ProductExport.class).build()) {
            WriteSheet writeSheet = EasyExcel.writerSheet("Danh Sach San Pham").build();
            int page = 0;
            int batchSize = 5000;
            Slice<ProductVariant> sliceResult;

            do {
                sliceResult = variantRepo.findAllVariantsForExport(PageRequest.of(page, batchSize));

                List<ProductExport> exportList = new ArrayList<>();
                for (ProductVariant v : sliceResult.getContent()) {
                    exportList.add(mapper.toExportDto(v));
                }

                excelWriter.write(exportList, writeSheet);
                page++;

                entityManager.clear();
            } while (sliceResult.hasNext());

        } catch (IOException e) {
            log.error("Lỗi xuất Excel: ", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }
}
