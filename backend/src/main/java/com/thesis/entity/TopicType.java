package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课题类型实体类
 */
@Data
public class TopicType {
    /** 类型ID */
    private Long id;
    /** 类型名称 */
    private String typeName;
    /** 创建时间 */
    private Date createTime;
}
