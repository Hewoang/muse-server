package com.muse.userserver.controller;

import com.muse.commonbase.domain.Menu;
import com.muse.commonbase.result.Result;
import com.muse.userserver.service.MenuService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/menu")
public class MenuController {

    @Resource
    private MenuService menuService;

    @PostMapping("/add")
    public Result addMenu(@RequestBody Menu menu) {
        return menuService.addMenu(menu);
    }

    @PostMapping("/update")
    public Result updateMenu(@RequestBody Menu menu) {
        return menuService.updateMenu(menu);
    }

    @DeleteMapping("/delete")
    public Result deleteMenu(@RequestParam("id") Integer id) {
        return menuService.deleteMenu(id);
    }

    @PostMapping("/batchDelete")
    public Result batchDeleteMenus(@RequestBody List<Integer> ids) {
        return menuService.batchDeleteMenus(ids);
    }

    @GetMapping("/getById")
    public Result getMenuById(@RequestParam("id") Integer id) {
        return menuService.getMenuById(id);
    }

    @GetMapping("/getAll")
    public Result getAllMenus() {
        return menuService.getAllMenus();
    }
}
