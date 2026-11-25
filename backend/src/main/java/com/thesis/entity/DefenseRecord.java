package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 答辩记录实体类
 */
@Data
public class DefenseRecord {
    /** 记录ID */
    private Long id;
    /** 答辩分组ID */
    private Long defenseGroupId;
    /** 学生ID */
    private Long studentId;
    /** 答辩成绩 */
    private Double score;
    /** 评语 */
    private String comment;
    /** 状态：0待答辩 1已完成 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;

    // 关联字段（非数据库字段）
    /** 学生姓名 */
    private String studentName;
    /** 学生学号 */
    private String studentNo;
    /** 分组名称 */
    private String groupName;
    /** 答辩日期 */
    private Date defenseDate;
    /** 答辩地点 */
    private String defenseLocation;
}
