package com.thesis.controller;

import com.thesis.common.Result;
import com.thesis.entity.Menu;
import com.thesis.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 查询所有菜单（树形） */
    @GetMapping("/list")
    public Result<List<Menu>> list() {
        return Result.success(menuService.findAll());
    }

    /** 根据角色ID查询菜单（动态菜单） */
    @GetMapping("/role/{roleId}")
    public Result<List<Menu>> findByRoleId(@PathVariable Long roleId) {
        return Result.success(menuService.findByRoleId(roleId));
    }

    /** 根据当前用户角色获取菜单 */
    @GetMapping("/current")
    public Result<List<Menu>> findCurrentMenus(HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        return Result.success(menuService.findByRoleId(roleId));
    }

    /** 根据ID查询菜单 */
    @GetMapping("/{id}")
    public Result<Menu> findById(@PathVariable Long id) {
        return Result.success(menuService.findById(id));
    }

    /** 新增菜单 */
    @PostMapping
    public Result<?> insert(@RequestBody Menu menu) {
        menuService.insert(menu);
        return Result.success("新增成功");
    }

    /** 更新菜单 */
    @PutMapping
    public Result<?> update(@RequestBody Menu menu) {
        menuService.update(menu);
        return Result.success("更新成功");
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success("删除成功");
    }
}
