package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 公告实体类
 */
@Data
public class Notice {
    /** 公告ID */
    private Long id;
    /** 公告标题 */
    private String title;
    /** 公告内容 */
    private String content;
    /** 发布者ID */
    private Long publisherId;
    /** 创建时间 */
    private Date createTime;

    // 关联字段（非数据库字段）
    /** 发布者姓名 */
    private String publisherName;
}
