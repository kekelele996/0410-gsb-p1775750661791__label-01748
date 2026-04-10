package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.service.InventoryService;
import com.warehouse.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/list")
    public Result<PageResult<InventoryVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(inventoryService.list(page, size, keyword)));
    }

    @GetMapping("/warning")
    public Result<List<InventoryVO>> warning() {
        return Result.success(inventoryService.warningList());
    }
}
