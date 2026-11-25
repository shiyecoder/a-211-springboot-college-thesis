package com.thesis.mapper;

import com.thesis.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色Mapper接口
 */
@Mapper
public interface RoleMapper {
    /** 查询所有角色 */
    List<Role> findAll();

    /** 根据ID查询角色 */
    Role findById(@Param("id") Long id);

    /** 新增角色 */
    int insert(Role role);

    /** 更新角色 */
    int update(Role role);

    /** 删除角色 */
    int deleteById(@Param("id") Long id);

    /** 为角色分配菜单（先删除原有菜单再重新分配） */
    int deleteRoleMenus(@Param("roleId") Long roleId);

    /** 批量插入角色菜单关联 */
    int insertRoleMenus(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /** 查询角色关联的菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
}
