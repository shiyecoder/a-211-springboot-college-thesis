package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class User {
    /** 用户ID */
    private Long id;
    /** 用户名（登录账号） */
    private String username;
    /** 密码（SHA-256加密） */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 头像路径 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 角色ID */
    private Long roleId;
    /** 学院ID */
    private Long collegeId;
    /** 专业ID */
    private Long majorId;
    /** 班级名称 */
    private String className;
    /** 学号 */
    private String studentNo;
    /** 工号 */
    private String teacherNo;
    /** 职称（教师用） */
    private String title;
    /** 研究方向（教师用） */
    private String direction;
    /** 账号状态：0禁用 1启用 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // 非数据库字段，用于关联查询
    /** 角色名称 */
    private String roleName;
    /** 学院名称 */
    private String collegeName;
    /** 专业名称 */
    private String majorName;
}
