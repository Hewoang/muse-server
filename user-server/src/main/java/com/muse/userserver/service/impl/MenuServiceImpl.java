package com.muse.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.muse.commonbase.domain.Menu;
import com.muse.commonbase.result.Result;
import com.muse.userserver.mapper.MenuMapper;
import com.muse.userserver.service.MenuService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuServiceImpl implements MenuService {

    @Resource
    private MenuMapper menuMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addMenu(Object menuObj) {
        Menu menu = (Menu) menuObj;
        if (menu.getName() == null || menu.getName().trim().isEmpty()) {
            return Result.error("菜单名称不能为空");
        }
        if (menuMapper.insert(menu) <= 0) {
            return Result.error("菜单添加失败");
        }
        saveMenuRoles(menu.getMenuId(), menu.getRoleids());
        return Result.success("菜单添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateMenu(Object menuObj) {
        Menu menu = (Menu) menuObj;
        if (menu.getMenuId() == null) {
            return Result.error("菜单ID不能为空");
        }
        if (menuMapper.updateById(menu) <= 0) {
            return Result.error("菜单更新失败");
        }
        saveMenuRoles(menu.getMenuId(), menu.getRoleids());
        return Result.success("菜单更新成功");
    }

    private void saveMenuRoles(Integer menuId, String roleids) {
        if (roleids != null && !roleids.trim().isEmpty()) {
            menuMapper.deleteRolePermByMenuId(menuId);
            String[] idArr = roleids.split(",\s*");
            for (String idStr : idArr) {
                Integer roleId = Integer.parseInt(idStr.trim());
                menuMapper.insertRolePerm(roleId, menuId);
            }
        }
    }

    @Override
    public Result deleteMenu(Integer menuId) {
        menuMapper.deleteRolePermByMenuId(menuId);
        if (menuMapper.deleteById(menuId) <= 0) {
            return Result.error("菜单删除失败");
        }
        return Result.success("菜单删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteMenus(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的菜单");
        }
        for (Integer id : ids) {
            Result result = deleteMenu(id);
            if (result.getCode() != 0 && result.getCode() != 200) {
                throw new RuntimeException("菜单 " + id + " 删除失败");
            }
        }
        return Result.success("成功删除" + ids.size() + "个菜单");
    }

    @Override
    public Result getMenuById(Integer menuId) {
        Menu menu = menuMapper.selectById(menuId);
        if (menu == null) {
            return Result.error("菜单不存在");
        }
        return Result.success(menu);
    }

    @Override
    public Result getAllMenus() {
        List<Menu> menus = menuMapper.selectAllMenusWithRoles();
        return Result.success(menus);
    }
}
