package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.CategoryResponse;
import com.hieu.order_tracking_system.dto.response.CategoryTreeResponse;
import com.hieu.order_tracking_system.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = BaseMapperConfig.class)
public interface CategoryMapper {

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.name")
    CategoryResponse toResponse(Category category);

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "children", ignore = true)
    CategoryTreeResponse toTreeResponse(Category category);
}