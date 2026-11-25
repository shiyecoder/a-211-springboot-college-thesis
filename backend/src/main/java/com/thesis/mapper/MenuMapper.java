package com.thesis.mapper;

import com.thesis.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface MenuMapper {
    /** 查询所有菜单 */
    List<Menu> findAll();

    /** 根据角色ID查询菜单列表 */
    List<Menu> findByRoleId(@Param("roleId") Long roleId);

    /** 根据ID查询菜单 */
    Menu findById(@Param("id") Long id);

    /** 新增菜单 */
    int insert(Menu menu);

    /** 更新菜单 */
    int update(Menu menu);

    /** 删除菜单 */
    int deleteById(@Param("id") Long id);

    /** 根据父ID查询子菜单 */
    List<Menu> findByParentId(@Param("parentId") Long parentId);
}
