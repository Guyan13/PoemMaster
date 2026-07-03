package com.poemaster.mapper.shop;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poemaster.entity.shop.UserPrivilege;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserPrivilegeMapper extends BaseMapper<UserPrivilege> {

    @Select("SELECT * FROM poemaster_user_privilege WHERE user_id = #{userId} AND deleted = 0 AND (expire_at IS NULL OR expire_at > #{now})")
    List<UserPrivilege> selectValidByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Select("SELECT * FROM poemaster_user_privilege WHERE user_id = #{userId} AND item_id = #{itemId} AND deleted = 0 AND (expire_at IS NULL OR expire_at > #{now})")
    List<UserPrivilege> selectValidByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId, @Param("now") LocalDateTime now);
}
