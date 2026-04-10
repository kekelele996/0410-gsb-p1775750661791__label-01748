package com.warehouse.controller;

import com.warehouse.annotation.Log;
import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.dto.StockOutDTO;
import com.warehouse.service.StockService;
import com.warehouse.vo.StockRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-out")
@RequiredArgsConstructor
public class StockOutController {

    private final StockService stockService;

    @GetMapping("/list")
    public Result<PageResult<StockRecordVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(stockService.listStockOut(page, size, keyword)));
    }

    @PostMapping
    @Log(module = "出库管理", action = "出库")
    public Result<Void> stockOut(@Valid @RequestBody StockOutDTO dto) {
        stockService.stockOut(dto);
        return Result.success();
    }
}
