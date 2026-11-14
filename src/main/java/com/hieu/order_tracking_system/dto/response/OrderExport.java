package com.hieu.order_tracking_system.dto.response;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class OrderExport implements Serializable {
    @ExcelProperty("Mã Đơn Hàng")
    @ColumnWidth(20)
    private String orderCode;

    @ExcelProperty("Tên Khách Hàng")
    @ColumnWidth(30)
    private String customerName;

    @ExcelProperty("Ngày Tạo")
    @ColumnWidth(25)
    private LocalDateTime createdDate;

    @ExcelProperty("Tổng Tiền")
    @ColumnWidth(20)
    private BigDecimal amount;

    @ExcelProperty("Trạng Thái")
    @ColumnWidth(20)
    private String status;

    @ExcelProperty("Đơn Vị Vận Chuyển")
    @ColumnWidth(30)
    private String carrierName;
}
