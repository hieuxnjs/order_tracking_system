package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;

public interface ExcelExportService {

    void exportOrders(
            OrderStatus status,
            CarrierCode carrierCode,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            HttpServletResponse response
    );

    void exportProducts(
            String categoryId,
            Boolean inStockOnly,
            HttpServletResponse response
    );
}
