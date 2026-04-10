package com.warehouse.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventoryVO {
    private Long id;
    private Long productId;
    private String productCode;
    private String productName;
    private String category;
    private String unit;
    private String spec;
    private BigDecimal price;
    private Integer quantity;
    private String location;
    private Integer warningQuantity;
    private Boolean warning;
}
