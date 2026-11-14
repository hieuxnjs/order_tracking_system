package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.ProductExport;
import com.hieu.order_tracking_system.dto.response.ProductListRes;
import com.hieu.order_tracking_system.entity.ProductVariant;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ProductAdminMapper {
    public ProductListRes toListRes(ProductVariant variant) {
        if (variant == null) return null;

        ProductListRes res = new ProductListRes();
        res.setVariantId(variant.getId());
        res.setSku(variant.getSku());
        res.setPrice(variant.getPrice());

        if (variant.getProduct() != null) {
            res.setProductId(variant.getProduct().getId());
            res.setName(variant.getProduct().getName() + " - " + variant.getVariantName());
            res.setDescription(variant.getProduct().getDescription());
            res.setWeightGram(variant.getProduct().getWeightGram());

            if (variant.getProduct().getCategory() != null) {
                res.setCategoryName(variant.getProduct().getCategory().getName());
                res.setCategoryId(variant.getProduct().getCategory().getId());
            }
        }

        int stock = 0;
        if (variant.getInventory() != null && variant.getInventory().getQuantityInStock() != null) {
            stock = variant.getInventory().getQuantityInStock();
        }
        res.setQuantityInStock(stock);

        if (stock <= 0) {
            res.setStatus("HẾT HÀNG");
        } else if (stock < 10) {
            res.setStatus("SẮP HẾT HÀNG");
        } else {
            res.setStatus("CÒN HÀNG");
        }

        return res;
    }

    public List<ProductListRes> toListResList(List<ProductVariant> variants) {
        List<ProductListRes> list = new ArrayList<>();
        if (variants != null) {
            for (ProductVariant variant : variants) {
                list.add(toListRes(variant));
            }
        }
        return list;
    }

    public ProductExport toExportDto(ProductVariant variant) {
        if (variant == null) return null;
        ProductExport dto = new ProductExport();
        dto.setSku(variant.getSku());
        dto.setPrice(variant.getPrice());

        if (variant.getProduct() != null) {
            dto.setProductName(variant.getProduct().getName() + " - " + variant.getVariantName());
            if (variant.getProduct().getCategory() != null) {
                dto.setCategoryName(variant.getProduct().getCategory().getName());
            }
        }

        if (variant.getInventory() != null && variant.getInventory().getQuantityInStock() != null) {
            dto.setQuantityInStock(variant.getInventory().getQuantityInStock());
        } else {
            dto.setQuantityInStock(0);
        }
        return dto;
    }
}
