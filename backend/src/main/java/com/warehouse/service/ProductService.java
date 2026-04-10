package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.ProductDTO;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.Product;
import com.warehouse.mapper.InventoryMapper;
import com.warehouse.mapper.ProductMapper;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final InventoryMapper inventoryMapper;

    public IPage<Product> list(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Product::getName, keyword).or().like(Product::getCode, keyword);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Product> listAll() {
        return productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)
        );
    }

    @Transactional
    public void add(ProductDTO dto) {
        if (productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getCode, dto.getCode())) > 0) {
            throw new BusinessException("商品编码已存在");
        }
        Product product = BeanUtil.copyProperties(dto, Product.class);
        product.setCreateTime(LocalDateTime.now());
        productMapper.insert(product);
        
        // 初始化库存记录
        Inventory inventory = new Inventory();
        inventory.setProductId(product.getId());
        inventory.setQuantity(0);
        inventory.setWarningQuantity(10);
        inventoryMapper.insert(inventory);
        log.info("新增商品: {}", product.getName());
    }

    public void update(ProductDTO dto) {
        Product exist = productMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException("商品不存在");
        }
        if (!exist.getCode().equals(dto.getCode())) {
            if (productMapper.selectCount(new LambdaQueryWrapper<Product>().eq(Product::getCode, dto.getCode())) > 0) {
                throw new BusinessException("商品编码已存在");
            }
        }
        Product product = BeanUtil.copyProperties(dto, Product.class);
        productMapper.updateById(product);
        log.info("更新商品: {}", product.getName());
    }

    @Transactional
    public void delete(Long id) {
        Inventory inventory = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, id)
        );
        if (inventory != null && inventory.getQuantity() > 0) {
            throw new BusinessException("该商品还有库存，无法删除");
        }
        productMapper.deleteById(id);
        inventoryMapper.delete(new LambdaQueryWrapper<Inventory>().eq(Inventory::getProductId, id));
        log.info("删除商品: {}", id);
    }
}
