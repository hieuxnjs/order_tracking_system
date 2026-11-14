package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.ReturnRes;
import com.hieu.order_tracking_system.entity.ReturnEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ReturnMapper {
    // map returnEntity -> dto returnRes
    public ReturnRes toReturnRes(ReturnEntity entity) {
        if (entity == null) {
            return null;
        }

        ReturnRes dto = new ReturnRes();
        dto.setReturnId(entity.getId());

        if (entity.getOrder() != null) {
            dto.setOrderId(entity.getOrder().getId());
            dto.setOrderCode(entity.getOrder().getOrderCode());
        }

        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            dto.setCustomerName(entity.getUser().getFullName());
        }

        dto.setReason(entity.getReason().name());
        dto.setOriginType(entity.getOriginType().name());
        dto.setStatus(entity.getStatus().name());
        dto.setRefundAmount(entity.getRefundAmount());
        dto.setNotes(entity.getNotes());
        dto.setCreatedAt(entity.getCreatedAt());

        return dto;
    }

    // map list returnenity -> list returnres
    public List<ReturnRes> toReturnResList(List<ReturnEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return new ArrayList<>();
        }
        List<ReturnRes> result = new ArrayList<>();

        for (ReturnEntity entity : entities) {
            ReturnRes response = toReturnRes(entity);
            result.add(response);
        }

        return result;
    }
}
