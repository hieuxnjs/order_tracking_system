package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.request.AddressRequest;
import com.hieu.order_tracking_system.dto.response.AddressResponse;
import com.hieu.order_tracking_system.entity.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = BaseMapperConfig.class)
public interface AddressMapper {

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isDefault", ignore = true)
    Address toEntity(AddressRequest request);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isDefault", ignore = true)
    void updateEntity(@MappingTarget Address entity, AddressRequest request);

    AddressResponse toResponse(Address entity);
}
