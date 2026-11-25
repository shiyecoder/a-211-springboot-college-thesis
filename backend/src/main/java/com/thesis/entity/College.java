package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 学院实体类
 */
@Data
public class College {
    /** 学院ID */
    private Long id;
    /** 学院名称 */
    private String collegeName;
    /** 创建时间 */
    private Date createTime;
}
