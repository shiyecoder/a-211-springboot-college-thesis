package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 论文文档实体类
 */
@Data
public class Document {
    /** 文档ID */
    private Long id;
    /** 学生ID */
    private Long studentId;
    /** 文档类型：开题报告/中期报告/毕业论文/答辩PPT */
    private String docType;
    /** 文件原始名称 */
    private String fileName;
    /** 文件存储路径 */
    private String filePath;
    /** 文件大小（字节） */
    private Long fileSize;
    /** 提交阶段 */
    private String stage;
    /** 创建时间 */
    private Date createTime;

    // 关联字段（非数据库字段）
    /** 学生姓名 */
    private String studentName;
    /** 学生学号 */
    private String studentNo;
}
