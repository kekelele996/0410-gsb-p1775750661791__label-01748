package com.warehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.Product;
import com.warehouse.mapper.InventoryMapper;
import com.warehouse.mapper.ProductMapper;
import com.warehouse.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final ProductMapper productMapper;

    public IPage<InventoryVO> list(Integer page, Integer size, String keyword) {
        Page<InventoryVO> pageParam = new Page<>(page, size);
        IPage<InventoryVO> result = inventoryMapper.selectPageWithProduct(pageParam, keyword);
        result.getRecords().forEach(vo ->
            vo.setWarning(vo.getQuantity() != null && vo.getWarningQuantity() != null
                && vo.getQuantity() <= vo.getWarningQuantity()));
        return result;
    }

    public List<InventoryVO> warningList() {
        List<Inventory> list = inventoryMapper.selectList(null);
        List<Long> productIds = list.stream().map(Inventory::getProductId).collect(Collectors.toList());
        if (productIds.isEmpty()) return List.of();
        
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds).stream()
            .collect(Collectors.toMap(Product::getId, p -> p));

        return list.stream()
            .filter(inv -> inv.getQuantity() <= inv.getWarningQuantity())
            .map(inv -> {
                InventoryVO vo = new InventoryVO();
                vo.setId(inv.getId());
                vo.setProductId(inv.getProductId());
                vo.setQuantity(inv.getQuantity());
                vo.setLocation(inv.getLocation());
                vo.setWarningQuantity(inv.getWarningQuantity());
                vo.setWarning(true);
                Product p = productMap.get(inv.getProductId());
                if (p != null) {
                    vo.setProductCode(p.getCode());
                    vo.setProductName(p.getName());
                    vo.setCategory(p.getCategory());
                    vo.setUnit(p.getUnit());
                    vo.setSpec(p.getSpec());
                    vo.setPrice(p.getPrice());
                }
                return vo;
            }).collect(Collectors.toList());
    }

    public long countWarning() {
        List<Inventory> list = inventoryMapper.selectList(null);
        return list.stream().filter(inv -> inv.getQuantity() <= inv.getWarningQuantity()).count();
    }

    public long totalStock() {
        List<Inventory> list = inventoryMapper.selectList(null);
        return list.stream().mapToLong(Inventory::getQuantity).sum();
    }
}
