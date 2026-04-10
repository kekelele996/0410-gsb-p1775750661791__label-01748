package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Inventory;
import com.warehouse.vo.InventoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
    
    @Update("UPDATE inventory SET quantity = quantity + #{delta} WHERE product_id = #{productId}")
    int updateQuantity(@Param("productId") Long productId, @Param("delta") Integer delta);

    @Update("UPDATE inventory SET location = #{location} WHERE product_id = #{productId}")
    int updateLocation(@Param("productId") Long productId, @Param("location") String location);

    @Select({"<script>",
        "SELECT i.id, i.product_id, i.quantity, i.location, i.warning_quantity, i.update_time,",
        "  p.code AS product_code, p.name AS product_name, p.category, p.unit, p.spec, p.price",
        "FROM inventory i LEFT JOIN product p ON i.product_id = p.id",
        "<where>",
        "  <if test='keyword != null and keyword != \"\"'>",
        "    AND (p.name LIKE CONCAT('%',#{keyword},'%') OR p.code LIKE CONCAT('%',#{keyword},'%'))",
        "  </if>",
        "</where>",
        "ORDER BY i.update_time DESC",
        "</script>"})
    IPage<InventoryVO> selectPageWithProduct(Page<?> page, @Param("keyword") String keyword);
}
