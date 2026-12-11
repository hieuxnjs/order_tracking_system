// service/impl/ExcelExportServiceImpl.java
package com.hieu.order_tracking_system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.hieu.order_tracking_system.dto.excel.OrderExcelDto;
import com.hieu.order_tracking_system.dto.excel.ProductExcelDto;
import com.hieu.order_tracking_system.entity.Order;
import com.hieu.order_tracking_system.entity.Payment;
import com.hieu.order_tracking_system.entity.Product;
import com.hieu.order_tracking_system.entity.ProductVariant;
import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.enums.StockStatus;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.repository.OrderRepository;
import com.hieu.order_tracking_system.repository.PaymentRepository;
import com.hieu.order_tracking_system.repository.ProductVariantRepository;
import com.hieu.order_tracking_system.service.ExcelExportService;
import com.hieu.order_tracking_system.service.specification.OrderSpecification;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private static final String EXCEL_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final DateTimeFormatter FILE_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DISPLAY_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductVariantRepository productVariantRepository;
    private final EntityManager entityManager;

    @Value("${app.export.batch-size:500}")
    private int batchSize;

    @Override
    @Transactional(readOnly = true)
    public void exportOrders(
            OrderStatus status,
            CarrierCode carrierCode,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            HttpServletResponse response
    ) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Thời gian bắt đầu (fromDate) không được sau thời gian kết thúc (toDate)"
            );
        }

        String fileName = "bao_cao_don_hang_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".xlsx";
        prepareExcelResponse(response, fileName);

        Specification<Order> spec = OrderSpecification.filter(null, status, carrierCode, fromDate, toDate);
        Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

        try (ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream(), OrderExcelDto.class)
                .autoCloseStream(false)
                .build()) {

            WriteSheet writeSheet = EasyExcel.writerSheet("Danh sách đơn hàng").build();
            int pageNumber = 0;
            long totalExported = 0;
            boolean hasNext;

            do {
                Pageable pageable = PageRequest.of(pageNumber, batchSize, sort);
                Page<Order> orderPage = orderRepository.findAll(spec, pageable);
                List<Order> orders = orderPage.getContent();

                if (orders.isEmpty()) {
                    // Vẫn ghi dòng header rỗng nếu không có dữ liệu nào để file Excel hợp lệ
                    if (pageNumber == 0) {
                        excelWriter.write(List.of(), writeSheet);
                    }
                    break;
                }

                // Batch-fetch Payment cho cả lô 500 đơn trong 1 câu SQL duy nhất (không N+1)
                List<String> orderIds = orders.stream().map(Order::getId).toList();
                Map<String, Payment> latestPaymentByOrderId = paymentRepository
                        .findAllActiveByOrderIdIn(orderIds)
                        .stream()
                        .collect(Collectors.toMap(
                                p -> p.getOrder().getId(),
                                Function.identity(),
                                (p1, p2) -> p1.getCreatedAt().isAfter(p2.getCreatedAt()) ? p1 : p2
                        ));

                List<OrderExcelDto> batchRows = orders.stream()
                        .map(order -> toOrderExcelDto(order, latestPaymentByOrderId.get(order.getId())))
                        .toList();

                excelWriter.write(batchRows, writeSheet);
                totalExported += batchRows.size();

                // Giải phóng Hibernate First-Level Cache sau mỗi lô để tránh tích tụ RAM gây OOM
                entityManager.clear();

                hasNext = orderPage.hasNext();
                pageNumber++;
            } while (hasNext);

            log.info("Streamed {} order row(s) to Excel file '{}'", totalExported, fileName);
        } catch (IOException ex) {
            log.error("Failed to stream Orders Excel export", ex);
            throw new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Xuất báo cáo đơn hàng thất bại", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void exportProducts(String categoryId, Boolean inStockOnly, HttpServletResponse response) {
        String fileName = "bao_cao_san_pham_" + LocalDateTime.now().format(FILE_TIME_FMT) + ".xlsx";
        prepareExcelResponse(response, fileName);

        String safeCategoryId = StringUtils.hasText(categoryId) ? categoryId.trim() : null;
        boolean filterInStock = Boolean.TRUE.equals(inStockOnly);
        Sort sort = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

        try (ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream(), ProductExcelDto.class)
                .autoCloseStream(false)
                .build()) {

            WriteSheet writeSheet = EasyExcel.writerSheet("Danh sách sản phẩm & SKU").build();
            int pageNumber = 0;
            long totalExported = 0;
            boolean hasNext;

            do {
                Pageable pageable = PageRequest.of(pageNumber, batchSize, sort);
                Page<ProductVariant> variantPage = productVariantRepository
                        .findActiveForExport(safeCategoryId, filterInStock, pageable);
                List<ProductVariant> variants = variantPage.getContent();

                if (variants.isEmpty()) {
                    if (pageNumber == 0) {
                        excelWriter.write(List.of(), writeSheet);
                    }
                    break;
                }

                List<ProductExcelDto> batchRows = variants.stream()
                        .map(this::toProductExcelDto)
                        .toList();

                excelWriter.write(batchRows, writeSheet);
                totalExported += batchRows.size();

                entityManager.clear();

                hasNext = variantPage.hasNext();
                pageNumber++;
            } while (hasNext);

            log.info("Streamed {} product variant row(s) to Excel file '{}'", totalExported, fileName);
        } catch (IOException ex) {
            log.error("Failed to stream Products Excel export", ex);
            throw new ApplicationException(ErrorCode.INTERNAL_SERVER_ERROR, "Xuất báo cáo sản phẩm thất bại", ex);
        }
    }

    private void prepareExcelResponse(HttpServletResponse response, String fileName) {
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        response.setContentType(EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encodedFileName
        );
    }

    private OrderExcelDto toOrderExcelDto(Order order, Payment payment) {
        String fullAddress = String.format("%s, %s, %s",
                order.getShippingDetail(),
                order.getShippingWardCommune(),
                order.getShippingProvinceCity());

        return OrderExcelDto.builder()
                .orderCode(order.getOrderCode())
                .trackingNumber(order.getTrackingNumber())
                .orderStatus(order.getOrderStatus().name())
                .carrier(order.getCarrierCode() != null ? order.getCarrierCode().getDisplayName() : "")
                .customerEmail(order.getUser() != null ? order.getUser().getEmail() : "")
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .shippingAddress(fullAddress)
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .shippingFee(order.getShippingFee())
                .shippingDiscountAmount(order.getShippingDiscountAmount())
                .grandTotal(order.getGrandTotal())
                .paymentMethod(payment != null ? payment.getPaymentMethod().name() : "")
                .paymentStatus(payment != null ? payment.getPaymentStatus().name() : "")
                .createdAt(order.getCreatedAt() != null ? order.getCreatedAt().format(DISPLAY_TIME_FMT) : "")
                .build();
    }

    private ProductExcelDto toProductExcelDto(ProductVariant variant) {
        Product product = variant.getProduct();
        StockStatus stockStatus = StockStatus.fromStock(variant.getQuantityInStock(), true);

        return ProductExcelDto.builder()
                .productId(product.getId())
                .productName(product.getName())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : "Chưa phân loại")
                .sku(variant.getSku())
                .variantName(variant.getVariantName())
                .price(variant.getPrice())
                .weightGram(variant.getWeightGram())
                .quantityInStock(variant.getQuantityInStock())
                .stockStatus(stockStatus.getLabel())
                .createdAt(variant.getCreatedAt() != null ? variant.getCreatedAt().format(DISPLAY_TIME_FMT) : "")
                .build();
    }
}