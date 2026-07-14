package com.muse.userserver.service;

import com.muse.commonbase.result.Result;

import java.util.List;

public interface MenuService {

    Result addMenu(Object menu);

    Result updateMenu(Object menu);

    Result deleteMenu(Integer menuId);

    Result batchDeleteMenus(List<Integer> ids);

    Result getMenuById(Integer menuId);

    Result getAllMenus();
}
