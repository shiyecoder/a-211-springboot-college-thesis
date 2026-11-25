package com.thesis.service.impl;

import com.thesis.entity.Menu;
import com.thesis.mapper.MenuMapper;
import com.thesis.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 */
@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private MenuMapper menuMapper;

    /**
     * 查询所有菜单，并构建树形结构
     */
    @Override
    public List<Menu> findAll() {
        List<Menu> allMenus = menuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单，并构建树形结构
     */
    @Override
    public List<Menu> findByRoleId(Long roleId) {
        List<Menu> menus = menuMapper.findByRoleId(roleId);
        return buildTree(menus);
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public Menu findById(Long id) {
        return menuMapper.findById(id);
    }

    /**
     * 新增菜单
     */
    @Override
    public void insert(Menu menu) {
        menu.setCreateTime(new Date());
        menuMapper.insert(menu);
    }

    /**
     * 更新菜单
     */
    @Override
    public void update(Menu menu) {
        menuMapper.update(menu);
    }

    /**
     * 删除菜单（同时删除子菜单）
     */
    @Override
    public void delete(Long id) {
        // 先删除子菜单
        List<Menu> children = menuMapper.findByParentId(id);
        if (children != null) {
            for (Menu child : children) {
                menuMapper.deleteById(child.getId());
            }
        }
        // 再删除当前菜单
        menuMapper.deleteById(id);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * 思路：先找到所有顶级菜单（parentId为0），然后递归设置子菜单
     * @param allMenus 所有菜单的平铺列表
     * @return 树形结构的菜单列表
     */
    private List<Menu> buildTree(List<Menu> allMenus) {
        // 筛选出顶级菜单（parentId为0或null）
        List<Menu> rootMenus = allMenus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0L)
                .collect(Collectors.toList());
        // 为每个顶级菜单递归设置子菜单
        for (Menu root : rootMenus) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return rootMenus;
    }

    /**
     * 递归获取子菜单
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<Menu> getChildren(Long parentId, List<Menu> allMenus) {
        List<Menu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        // 递归设置子菜单的子菜单
        for (Menu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
