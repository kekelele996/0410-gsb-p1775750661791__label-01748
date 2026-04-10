package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.StockInDTO;
import com.warehouse.dto.StockOutDTO;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import com.warehouse.util.UserContext;
import com.warehouse.vo.StockRecordVO;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockInMapper stockInMapper;
    private final StockOutMapper stockOutMapper;
    private final InventoryMapper inventoryMapper;
    private final ProductMapper productMapper;
    private final SysUserMapper userMapper;

    public IPage<StockRecordVO> listStockIn(Integer page, Integer size, String keyword) {
        Page<StockIn> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StockIn> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(StockIn::getOrderNo, keyword)
                .or().like(StockIn::getSupplier, keyword));
        }
        wrapper.orderByDesc(StockIn::getCreateTime);
        IPage<StockIn> result = stockInMapper.selectPage(pageParam, wrapper);
        return convertToVO(result, true);
    }

    public IPage<StockRecordVO> listStockOut(Integer page, Integer size, String keyword) {
        Page<StockOut> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StockOut> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(StockOut::getOrderNo, keyword)
                .or().like(StockOut::getReceiver, keyword));
        }
        wrapper.orderByDesc(StockOut::getCreateTime);
        IPage<StockOut> result = stockOutMapper.selectPage(pageParam, wrapper);
        return convertToVO(result, false);
    }

    @Transactional
    public void stockIn(StockInDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        StockIn stockIn = new StockIn();
        stockIn.setOrderNo("IN" + IdUtil.getSnowflakeNextIdStr());
        stockIn.setProductId(dto.getProductId());
        stockIn.setQuantity(dto.getQuantity());
        stockIn.setPrice(dto.getPrice());
        stockIn.setSupplier(dto.getSupplier());
        stockIn.setRemark(dto.getRemark());
        stockIn.setOperatorId(UserContext.getUserId());
        stockIn.setCreateTime(LocalDateTime.now());
        stockInMapper.insert(stockIn);

        // 更新库存
        Inventory inventory = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, dto.getProductId())
        );
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProductId(dto.getProductId());
            inventory.setQuantity(dto.getQuantity());
            inventory.setLocation(dto.getLocation());
            inventory.setWarningQuantity(10);
            inventoryMapper.insert(inventory);
        } else {
            inventoryMapper.updateQuantity(dto.getProductId(), dto.getQuantity());
            if (StrUtil.isNotBlank(dto.getLocation())) {
                inventoryMapper.updateLocation(dto.getProductId(), dto.getLocation());
            }
        }
        log.info("入库成功: 商品={}, 数量={}", product.getName(), dto.getQuantity());
    }

    @Transactional
    public void stockOut(StockOutDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        Inventory inventory = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, dto.getProductId())
        );
        if (inventory == null || inventory.getQuantity() < dto.getQuantity()) {
            throw new BusinessException("库存不足");
        }

        StockOut stockOut = new StockOut();
        stockOut.setOrderNo("OUT" + IdUtil.getSnowflakeNextIdStr());
        stockOut.setProductId(dto.getProductId());
        stockOut.setQuantity(dto.getQuantity());
        stockOut.setReceiver(dto.getReceiver());
        stockOut.setRemark(dto.getRemark());
        stockOut.setOperatorId(UserContext.getUserId());
        stockOut.setCreateTime(LocalDateTime.now());
        stockOutMapper.insert(stockOut);

        inventoryMapper.updateQuantity(dto.getProductId(), -dto.getQuantity());
        log.info("出库成功: 商品={}, 数量={}", product.getName(), dto.getQuantity());
    }

    public List<StockRecordVO> recentStockIn(int limit) {
        Page<StockIn> page = new Page<>(1, limit);
        IPage<StockIn> result = stockInMapper.selectPage(page, 
            new LambdaQueryWrapper<StockIn>().orderByDesc(StockIn::getCreateTime));
        return convertToVO(result, true).getRecords();
    }

    public List<StockRecordVO> recentStockOut(int limit) {
        Page<StockOut> page = new Page<>(1, limit);
        IPage<StockOut> result = stockOutMapper.selectPage(page, 
            new LambdaQueryWrapper<StockOut>().orderByDesc(StockOut::getCreateTime));
        return convertToVO(result, false).getRecords();
    }

    private <T> IPage<StockRecordVO> convertToVO(IPage<T> page, boolean isIn) {
        List<Long> productIds = page.getRecords().stream()
            .map(r -> isIn ? ((StockIn)r).getProductId() : ((StockOut)r).getProductId())
            .distinct().collect(Collectors.toList());
        
        Map<Long, Product> productMap = productIds.isEmpty() ? Map.of() :
            productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<Long> userIds = page.getRecords().stream()
            .map(r -> isIn ? ((StockIn)r).getOperatorId() : ((StockOut)r).getOperatorId())
            .filter(id -> id != null).distinct().collect(Collectors.toList());
        
        Map<Long, SysUser> userMap = userIds.isEmpty() ? Map.of() :
            userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));

        List<StockRecordVO> records = page.getRecords().stream().map(r -> {
            StockRecordVO vo = new StockRecordVO();
            if (isIn) {
                StockIn si = (StockIn) r;
                BeanUtil.copyProperties(si, vo);
                vo.setSupplier(si.getSupplier());
            } else {
                StockOut so = (StockOut) r;
                BeanUtil.copyProperties(so, vo);
                vo.setReceiver(so.getReceiver());
            }
            Product p = productMap.get(vo.getProductId());
            if (p != null) {
                vo.setProductCode(p.getCode());
                vo.setProductName(p.getName());
            }
            Long opId = isIn ? ((StockIn)r).getOperatorId() : ((StockOut)r).getOperatorId();
            SysUser u = userMap.get(opId);
            if (u != null) {
                vo.setOperatorName(u.getRealName() != null ? u.getRealName() : u.getUsername());
            }
            return vo;
        }).collect(Collectors.toList());

        Page<StockRecordVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return result;
    }
}
