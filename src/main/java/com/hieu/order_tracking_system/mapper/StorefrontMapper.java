package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.CategoryStorefrontRes;
import com.hieu.order_tracking_system.dto.response.ProductStorefrontRes;
import com.hieu.order_tracking_system.entity.Category;
import com.hieu.order_tracking_system.entity.ProductVariant;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StorefrontMapper {

    public CategoryStorefrontRes toCategoryRes(Category category) {
        if (category == null) return null;
        CategoryStorefrontRes res = new CategoryStorefrontRes();
        res.setCategoryId(category.getId());
        res.setName(category.getName());
        return res;
    }

    public List<CategoryStorefrontRes> toCategoryResList(List<Category> categories) {
        List<CategoryStorefrontRes> list = new ArrayList<>();
        if (categories != null) {
            for (Category c : categories) {
                list.add(toCategoryRes(c));
            }
        }
        return list;
    }

    public ProductStorefrontRes toProductRes(ProductVariant variant) {
        if (variant == null) return null;
        ProductStorefrontRes res = new ProductStorefrontRes();
        res.setVariantId(variant.getId());
        res.setPrice(variant.getPrice());

        if (variant.getProduct() != null) {
            res.setProductId(variant.getProduct().getId());
            res.setFullName(variant.getProduct().getName() + " - " + variant.getVariantName());

            if (variant.getProduct().getCategory() != null) {
                res.setCategoryName(variant.getProduct().getCategory().getName());
            }
        } else {
            res.setFullName(variant.getVariantName());
        }

        boolean hasStock = false;
        if (variant.getInventory() != null && variant.getInventory().getQuantityInStock() != null) {
            if (variant.getInventory().getQuantityInStock() > 0) {
                hasStock = true;
            }
        }
        res.setInStock(hasStock);

        return res;
    }

    public List<ProductStorefrontRes> toProductResList(List<ProductVariant> variants) {
        List<ProductStorefrontRes> list = new ArrayList<>();
        if (variants != null) {
            for (ProductVariant v : variants) {
                list.add(toProductRes(v));
            }
        }
        return list;
    }
}
