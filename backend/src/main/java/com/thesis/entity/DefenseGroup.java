package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 答辩分组实体类
 */
@Data
public class DefenseGroup {
    /** 分组ID */
    private Long id;
    /** 分组名称 */
    private String groupName;
    /** 答辩日期 */
    private Date defenseDate;
    /** 答辩地点 */
    private String defenseLocation;
    /** 评审教师ID列表（逗号分隔） */
    private String teacherIds;
    /** 描述/要求 */
    private String description;
    /** 创建时间 */
    private Date createTime;

    // 关联字段（非数据库字段）
    /** 评审教师名称列表 */
    private String teacherNames;
}
