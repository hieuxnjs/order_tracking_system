package com.hieu.order_tracking_system.dto.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@HeadRowHeight(26)
@ContentRowHeight(20)
public class OrderExcelDto {

    @ExcelProperty("Mã đơn hàng")
    @ColumnWidth(22)
    private String orderCode;

    @ExcelProperty("Mã vận đơn")
    @ColumnWidth(24)
    private String trackingNumber;

    @ExcelProperty("Trạng thái đơn")
    @ColumnWidth(18)
    private String orderStatus;

    @ExcelProperty("Đơn vị vận chuyển")
    @ColumnWidth(18)
    private String carrier;

    @ExcelProperty("Email khách hàng")
    @ColumnWidth(26)
    private String customerEmail;

    @ExcelProperty("Người nhận")
    @ColumnWidth(22)
    private String recipientName;

    @ExcelProperty("Số điện thoại")
    @ColumnWidth(16)
    private String recipientPhone;

    @ExcelProperty("Địa chỉ giao hàng")
    @ColumnWidth(40)
    private String shippingAddress;

    @ExcelProperty("Tiền hàng (VND)")
    @ColumnWidth(18)
    @NumberFormat("#,##0")
    private BigDecimal subtotal;

    @ExcelProperty("Giảm giá SP (VND)")
    @ColumnWidth(18)
    @NumberFormat("#,##0")
    private BigDecimal discountAmount;

    @ExcelProperty("Phí vận chuyển (VND)")
    @ColumnWidth(20)
    @NumberFormat("#,##0")
    private BigDecimal shippingFee;

    @ExcelProperty("Giảm phí ship (VND)")
    @ColumnWidth(20)
    @NumberFormat("#,##0")
    private BigDecimal shippingDiscountAmount;

    @ExcelProperty("Tổng thanh toán (VND)")
    @ColumnWidth(22)
    @NumberFormat("#,##0")
    private BigDecimal grandTotal;

    @ExcelProperty("Phương thức TT")
    @ColumnWidth(16)
    private String paymentMethod;

    @ExcelProperty("Trạng thái TT")
    @ColumnWidth(16)
    private String paymentStatus;

    @ExcelProperty("Ngày tạo")
    @ColumnWidth(22)
    private String createdAt;
}