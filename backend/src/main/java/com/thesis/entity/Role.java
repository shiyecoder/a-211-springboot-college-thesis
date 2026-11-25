package com.thesis.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 角色实体类
 */
@Data
public class Role {
    /** 角色ID */
    private Long id;
    /** 角色名称 */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
    /** 状态：0禁用 1启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 关联的菜单ID列表（非数据库字段） */
    private List<Long> menuIds;
}
