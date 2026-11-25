package com.thesis.service;

import com.thesis.entity.Role;
import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 查询所有角色
     * @return 角色列表
     */
    List<Role> findAll();

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    Role findById(Long id);

    /**
     * 新增角色
     * @param role 角色信息
     */
    void insert(Role role);

    /**
     * 更新角色
     * @param role 角色信息
     */
    void update(Role role);

    /**
     * 删除角色
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 为角色分配菜单权限
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询角色关联的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);
}
