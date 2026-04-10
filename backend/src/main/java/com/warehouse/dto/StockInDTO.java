package com.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class StockInDTO {
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    @NotNull(message = "入库数量不能为空")
    @Min(value = 1, message = "入库数量必须大于0")
    private Integer quantity;
    private BigDecimal price;
    private String supplier;
    private String location;
    private String remark;
}
