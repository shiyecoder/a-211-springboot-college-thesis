package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.PlagiarismCheck;
import java.util.List;
import java.util.Map;

/**
 * 查重检测服务接口
 */
public interface PlagiarismCheckService {

    /**
     * 分页查询查重记录列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param studentId 学生ID
     * @param status 状态
     * @param studentName 学生姓名（模糊查询）
     * @return 分页结果
     */
    PageResult<PlagiarismCheck> findList(Integer pageNum, Integer pageSize,
                                         Long studentId, Integer status, String studentName);

    /**
     * 根据ID查询查重记录
     * @param id 记录ID
     * @return 查重记录
     */
    PlagiarismCheck findById(Long id);

    /**
     * 根据文档ID查询查重记录
     * @param documentId 文档ID
     * @return 查重记录
     */
    PlagiarismCheck findByDocumentId(Long documentId);

    /**
     * 新增查重记录
     * @param check 查重记录信息
     */
    void insert(PlagiarismCheck check);

    /**
     * 更新查重记录（更新检测结果）
     * @param check 查重记录信息
     */
    void update(PlagiarismCheck check);

    /**
     * 删除查重记录
     * @param id 记录ID
     */
    void delete(Long id);

    /**
     * 统计查重状态分布
     * @return 统计结果
     */
    List<Map<String, Object>> countByStatus();
}
