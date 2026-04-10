package com.warehouse.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDTO {
    private Long id;
    @NotBlank(message = "商品编码不能为空")
    private String code;
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private String category;
    private String unit;
    private String spec;
    private BigDecimal price;
    private Integer status = 1;
}
