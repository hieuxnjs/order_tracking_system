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
public class ProductExcelDto {

    @ExcelProperty("Mã sản phẩm")
    @ColumnWidth(38)
    private String productId;

    @ExcelProperty("Tên sản phẩm")
    @ColumnWidth(30)
    private String productName;

    @ExcelProperty("Danh mục")
    @ColumnWidth(22)
    private String categoryName;

    @ExcelProperty("Mã SKU")
    @ColumnWidth(20)
    private String sku;

    @ExcelProperty("Tên biến thể")
    @ColumnWidth(28)
    private String variantName;

    @ExcelProperty("Giá bán (VND)")
    @ColumnWidth(18)
    @NumberFormat("#,##0")
    private BigDecimal price;

    @ExcelProperty("Trọng lượng (g)")
    @ColumnWidth(16)
    @NumberFormat("#,##0")
    private Integer weightGram;

    @ExcelProperty("Tồn kho")
    @ColumnWidth(14)
    @NumberFormat("#,##0")
    private Integer quantityInStock;

    @ExcelProperty("Trạng thái kho")
    @ColumnWidth(16)
    private String stockStatus;

    @ExcelProperty("Ngày tạo")
    @ColumnWidth(22)
    private String createdAt;
}