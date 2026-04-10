package com.warehouse.controller;

import com.warehouse.annotation.Log;
import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.dto.ProductDTO;
import com.warehouse.entity.Product;
import com.warehouse.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/list")
    public Result<PageResult<Product>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(productService.list(page, size, keyword)));
    }

    @GetMapping("/all")
    public Result<List<Product>> all() {
        return Result.success(productService.listAll());
    }

    @PostMapping
    @Log(module = "商品管理", action = "新增")
    public Result<Void> add(@Valid @RequestBody ProductDTO dto) {
        productService.add(dto);
        return Result.success();
    }

    @PutMapping
    @Log(module = "商品管理", action = "更新")
    public Result<Void> update(@Valid @RequestBody ProductDTO dto) {
        productService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log(module = "商品管理", action = "删除")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }
}
