package com.warehouse.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StockRecordVO {
    private Long id;
    private String orderNo;
    private Long productId;
    private String productCode;
    private String productName;
    private Integer quantity;
    private BigDecimal price;
    private String supplier;
    private String receiver;
    private String remark;
    private String operatorName;
    private LocalDateTime createTime;
}
