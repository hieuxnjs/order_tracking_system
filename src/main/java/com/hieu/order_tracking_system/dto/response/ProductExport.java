package com.hieu.order_tracking_system.dto.response;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductExport implements Serializable {

    @ExcelProperty("Mã SKU")
    @ColumnWidth(20)
    private String sku;

    @ExcelProperty("Tên Sản Phẩm")
    @ColumnWidth(40)
    private String productName;

    @ExcelProperty("Danh Mục")
    @ColumnWidth(25)
    private String categoryName;

    @ExcelProperty("Giá (VND)")
    @ColumnWidth(20)
    private BigDecimal price;

    @ExcelProperty("Tồn Kho")
    @ColumnWidth(15)
    private Integer quantityInStock;
}
