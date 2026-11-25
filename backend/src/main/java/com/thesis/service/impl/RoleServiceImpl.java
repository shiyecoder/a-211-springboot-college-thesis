package com.thesis.service.impl;

import com.thesis.entity.Role;
import com.thesis.mapper.RoleMapper;
import com.thesis.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 角色服务实现类
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    /**
     * 查询所有角色
     */
    @Override
    public List<Role> findAll() {
        return roleMapper.findAll();
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public Role findById(Long id) {
        return roleMapper.findById(id);
    }

    /**
     * 新增角色
     */
    @Override
    public void insert(Role role) {
        role.setCreateTime(new Date());
        roleMapper.insert(role);
    }

    /**
     * 更新角色
     */
    @Override
    public void update(Role role) {
        roleMapper.update(role);
    }

    /**
     * 删除角色
     */
    @Override
    public void delete(Long id) {
        roleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单权限：先删除已有的关联，再重新分配
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除该角色已有的菜单关联
        roleMapper.deleteRoleMenus(roleId);
        // 如果菜单列表不为空，批量插入新的角色菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMapper.insertRoleMenus(roleId, menuIds);
        }
    }

    /**
     * 查询角色关联的菜单ID列表
     */
    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return roleMapper.findMenuIdsByRoleId(roleId);
    }
}
