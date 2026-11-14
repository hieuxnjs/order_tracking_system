package com.hieu.order_tracking_system.enums;

public enum ReturnStatus {
    REQUESTED,          // Khách hàng vừa gửi yêu cầu
    APPROVED,           // Người bán Đã phê duyệt
    REJECTED,           // Người bán Từ chối trả hàng
    IN_TRANSIT,         // Hàng hoàn đang trên đường về kho
    WAREHOUSE_RECEIVED, // Kho đã nhận được hàng hoàn
    RESTOCKED,          // Đã nhập lại vào kho
    REFUNDED          // Đã hoàn tiền cho khách
}
