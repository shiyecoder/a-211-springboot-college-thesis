package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课题实体类
 */
@Data
public class Topic {
    /** 课题ID */
    private Long id;
    /** 课题标题 */
    private String title;
    /** 课题类型ID */
    private Long topicTypeId;
    /** 发布教师ID */
    private Long teacherId;
    /** 课题描述 */
    private String description;
    /** 课题要求 */
    private String requirements;
    /** 最大学生人数 */
    private Integer maxStudents;
    /** 当前已选学生人数 */
    private Integer currentStudents;
    /** 状态：0待审核 1已通过 2已驳回 */
    private Integer status;
    /** 审核意见 */
    private String auditOpinion;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // 关联字段（非数据库字段）
    /** 课题类型名称 */
    private String typeName;
    /** 教师姓名 */
    private String teacherName;
    /** 教师研究方向 */
    private String teacherDirection;
}
