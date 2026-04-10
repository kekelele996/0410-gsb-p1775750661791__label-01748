package com.warehouse.controller;

import com.warehouse.annotation.Log;
import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.dto.StockInDTO;
import com.warehouse.service.StockService;
import com.warehouse.vo.StockRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-in")
@RequiredArgsConstructor
public class StockInController {

    private final StockService stockService;

    @GetMapping("/list")
    public Result<PageResult<StockRecordVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(stockService.listStockIn(page, size, keyword)));
    }

    @PostMapping
    @Log(module = "入库管理", action = "入库")
    public Result<Void> stockIn(@Valid @RequestBody StockInDTO dto) {
        stockService.stockIn(dto);
        return Result.success();
    }
}
