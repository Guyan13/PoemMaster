package com.poemaster.mapper.shop;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.shop.ShopItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShopItemMapper extends BaseMapper<ShopItem> {

    @Update("UPDATE poemaster_shop_item SET stock = stock - 1, updated_at = NOW() " +
            "WHERE id = #{itemId} AND stock > 0 AND deleted = 0")
    int decrementStock(@Param("itemId") Long itemId);
}
