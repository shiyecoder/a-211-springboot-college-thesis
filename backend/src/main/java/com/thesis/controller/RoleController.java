package com.thesis.controller;

import com.thesis.common.Result;
import com.thesis.entity.Role;
import com.thesis.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /** 查询所有角色 */
    @GetMapping("/list")
    public Result<List<Role>> list() {
        return Result.success(roleService.findAll());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result<Role> findById(@PathVariable Long id) {
        return Result.success(roleService.findById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result<?> insert(@RequestBody Role role) {
        roleService.insert(role);
        return Result.success("新增成功");
    }

    /** 更新角色 */
    @PutMapping
    public Result<?> update(@RequestBody Role role) {
        roleService.update(role);
        return Result.success("更新成功");
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success("删除成功");
    }

    /** 为角色分配菜单 */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = ((List<?>) params.get("menuIds")).stream()
                .map(id -> Long.valueOf(id.toString())).collect(java.util.stream.Collectors.toList());
        roleService.assignMenus(roleId, menuIds);
        return Result.success("菜单分配成功");
    }

    /** 查询角色已分配的菜单ID */
    @GetMapping("/menus/{roleId}")
    public Result<List<Long>> findMenuIds(@PathVariable Long roleId) {
        return Result.success(roleService.findMenuIdsByRoleId(roleId));
    }
}
