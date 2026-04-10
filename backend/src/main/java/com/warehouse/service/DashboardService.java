package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.Product;
import com.warehouse.entity.StockIn;
import com.warehouse.entity.StockOut;
import com.warehouse.mapper.ProductMapper;
import com.warehouse.mapper.StockInMapper;
import com.warehouse.mapper.StockOutMapper;
import com.warehouse.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ProductMapper productMapper;
    private final StockInMapper stockInMapper;
    private final StockOutMapper stockOutMapper;
    private final InventoryService inventoryService;
    private final StockService stockService;

    public DashboardVO getStats() {
        DashboardVO vo = new DashboardVO();
        
        vo.setProductCount(productMapper.selectCount(null));
        vo.setTotalStock(inventoryService.totalStock());
        vo.setWarningCount(inventoryService.countWarning());
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        vo.setTodayIn(stockInMapper.selectCount(
            new LambdaQueryWrapper<StockIn>().ge(StockIn::getCreateTime, todayStart)
        ));
        vo.setTodayOut(stockOutMapper.selectCount(
            new LambdaQueryWrapper<StockOut>().ge(StockOut::getCreateTime, todayStart)
        ));
        
        vo.setRecentIn(stockService.recentStockIn(5));
        vo.setRecentOut(stockService.recentStockOut(5));
        
        return vo;
    }
}
