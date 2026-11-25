package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 专业实体类
 */
@Data
public class Major {
    /** 专业ID */
    private Long id;
    /** 专业名称 */
    private String majorName;
    /** 所属学院ID */
    private Long collegeId;
    /** 创建时间 */
    private Date createTime;
    /** 学院名称（非数据库字段） */
    private String collegeName;
}
