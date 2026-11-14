package com.hieu.order_tracking_system.mapper;

import com.hieu.order_tracking_system.dto.response.OrderAdminListRes;
import com.hieu.order_tracking_system.dto.response.OrderExport;
import com.hieu.order_tracking_system.entity.OrderEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderAdminMapper {

    public OrderAdminListRes toAdminListRes(OrderEntity entity) {
        if (entity == null) return null;

        OrderAdminListRes res = new OrderAdminListRes();
        res.setOrderId(entity.getId());
        res.setOrderCode(entity.getOrderCode());
        res.setCreatedDate(entity.getCreatedAt());
        res.setAmount(entity.getGrandTotal());
        res.setStatus(entity.getOrderStatus().name());

        if (entity.getUser() != null) {
            res.setCustomerName(entity.getUser().getFullName());
        }

        if (entity.getCarrier() != null) {
            res.setAssignedCarrier(entity.getCarrier().getCarrierName());
        } else {
            res.setAssignedCarrier("Unassigned"); // Khớp với UI
        }

        return res;
    }

    public List<OrderAdminListRes> toAdminListResList(List<OrderEntity> entities) {
        List<OrderAdminListRes> list = new ArrayList<>();
        if (entities != null) {
            for (OrderEntity entity : entities) {
                list.add(toAdminListRes(entity));
            }
        }
        return list;
    }

    public OrderExport toExportDto(OrderEntity entity) {
        if (entity == null) return null;

        OrderExport dto = new OrderExport();
        dto.setOrderCode(entity.getOrderCode());
        dto.setCreatedDate(entity.getCreatedAt());
        dto.setAmount(entity.getGrandTotal());
        dto.setStatus(entity.getOrderStatus().name());

        if (entity.getUser() != null) {
            dto.setCustomerName(entity.getUser().getFullName());
        }
        if (entity.getCarrier() != null) {
            dto.setCarrierName(entity.getCarrier().getCarrierName());
        } else {
            dto.setCarrierName("Chưa phân công");
        }

        return dto;
    }
}
