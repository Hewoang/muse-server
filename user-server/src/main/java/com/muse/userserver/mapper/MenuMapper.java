package com.muse.userserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.muse.commonbase.domain.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
    List<Menu> selectMenuByUserId(Long userId);

    List<Menu> selectAllMenusWithRoles();

    void deleteRolePermByMenuId(@Param("menuId") Integer menuId);

    void insertRolePerm(@Param("roleId") Integer roleId, @Param("menuId") Integer menuId);
}
