package com.thesis.entity;

import lombok.Data;
import java.util.Date;

/**
 * 查重记录实体类
 */
@Data
public class PlagiarismCheck {
    /** 记录ID */
    private Long id;
    /** 文档ID */
    private Long documentId;
    /** 学生ID */
    private Long studentId;
    /** 状态：0待检测 1检测中 2已完成 */
    private Integer status;
    /** 相似率（百分比） */
    private Double similarityRate;
    /** 查重报告路径 */
    private String reportPath;
    /** 修改建议 */
    private String suggestion;
    /** 检测时间 */
    private Date checkTime;
    /** 创建时间 */
    private Date createTime;

    // 关联字段（非数据库字段）
    /** 学生姓名 */
    private String studentName;
    /** 学生学号 */
    private String studentNo;
    /** 文档名称 */
    private String fileName;
}
