package com.hieu.order_tracking_system.controller;

import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.service.ExcelExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/exports")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Excel Report Export", description = "[ADMIN] Xuất báo cáo đơn hàng và sản phẩm dạng Batch Streaming bằng Alibaba EasyExcel")
public class ExportController {

    private final ExcelExportService excelExportService;

    @GetMapping("/orders")
    @Operation(summary = "[ADMIN] Xuất báo cáo danh sách đơn hàng ra file .xlsx (Batch Streaming)")
    public void exportOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) CarrierCode carrierCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            HttpServletResponse response
    ) {
        excelExportService.exportOrders(status, carrierCode, fromDate, toDate, response);
    }

    @GetMapping("/products")
    @Operation(summary = "[ADMIN] Xuất báo cáo danh sách sản phẩm & tồn kho SKU ra file .xlsx (Batch Streaming)")
    public void exportProducts(
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Boolean inStockOnly,
            HttpServletResponse response
    ) {
        excelExportService.exportProducts(categoryId, inStockOnly, response);
    }
}
