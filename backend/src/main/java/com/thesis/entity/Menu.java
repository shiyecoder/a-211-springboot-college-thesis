package com.thesis.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class Menu {
    /** 菜单ID */
    private Long id;
    /** 菜单名称 */
    private String menuName;
    /** 父菜单ID，0为顶级菜单 */
    private Long parentId;
    /** 路由路径 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 图标 */
    private String icon;
    /** 排序号 */
    private Integer sortOrder;
    /** 状态：0隐藏 1显示 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 子菜单列表（非数据库字段） */
    private List<Menu> children;
}
