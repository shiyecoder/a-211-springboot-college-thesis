package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 选题申报实体类
 */
@Data
public class TopicApplication {
    /** 申报ID */
    private Long id;
    /** 课题ID */
    private Long topicId;
    /** 学生ID */
    private Long studentId;
    /** 状态：0待审核 1已通过 2已驳回 */
    private Integer status;
    /** 驳回原因 */
    private String rejectReason;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;

    // 关联字段（非数据库字段）
    /** 课题标题 */
    private String topicTitle;
    /** 学生姓名 */
    private String studentName;
    /** 学生学号 */
    private String studentNo;
    /** 教师姓名 */
    private String teacherName;
    /** 教师职称 */
    private String teacherTitle;
    /** 教师研究方向 */
    private String teacherDirection;
    /** 教师电话 */
    private String teacherPhone;
    /** 教师邮箱 */
    private String teacherEmail;
    /** 课题类型名称 */
    private String typeName;
}
