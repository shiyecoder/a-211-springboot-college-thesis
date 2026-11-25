package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.Document;
import java.util.List;
import java.util.Map;

/**
 * 论文文档服务接口
 */
public interface DocumentService {

    /**
     * 分页查询文档列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param studentId 学生ID
     * @param docType 文档类型
     * @param studentName 学生姓名（模糊查询）
     * @return 分页结果
     */
    PageResult<Document> findList(Integer pageNum, Integer pageSize,
                                  Long studentId, String docType, String studentName);

    /**
     * 根据ID查询文档
     * @param id 文档ID
     * @return 文档信息
     */
    Document findById(Long id);

    /**
     * 新增文档（上传文件记录）
     * @param document 文档信息
     */
    void insert(Document document);

    /**
     * 删除文档
     * @param id 文档ID
     */
    void delete(Long id);

    /**
     * 按月统计文档提交数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByMonth();

    /**
     * 按文档类型统计数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByDocType();
}
