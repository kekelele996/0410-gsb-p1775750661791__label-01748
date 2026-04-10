package com.warehouse.vo;

import lombok.Data;
import java.util.List;

@Data
public class DashboardVO {
    private Long productCount;
    private Long totalStock;
    private Long todayIn;
    private Long todayOut;
    private Long warningCount;
    private List<StockRecordVO> recentIn;
    private List<StockRecordVO> recentOut;
}
