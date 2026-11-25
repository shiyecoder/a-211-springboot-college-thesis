package com.thesis.service;

import com.thesis.entity.Menu;
import java.util.List;

/**
 * 菜单服务接口
 */
public interface MenuService {

    /**
     * 查询所有菜单（树形结构）
     * @return 树形菜单列表
     */
    List<Menu> findAll();

    /**
     * 根据角色ID查询菜单（树形结构）
     * @param roleId 角色ID
     * @return 树形菜单列表
     */
    List<Menu> findByRoleId(Long roleId);

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    Menu findById(Long id);

    /**
     * 新增菜单
     * @param menu 菜单信息
     */
    void insert(Menu menu);

    /**
     * 更新菜单
     * @param menu 菜单信息
     */
    void update(Menu menu);

    /**
     * 删除菜单
     * @param id 菜单ID
     */
    void delete(Long id);
}
