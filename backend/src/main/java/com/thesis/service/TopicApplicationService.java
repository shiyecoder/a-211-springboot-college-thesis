package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.TopicApplication;

/**
 * 选题申报服务接口
 */
public interface TopicApplicationService {

    /**
     * 学生申请选题
     * @param studentId 学生ID
     * @param topicId 课题ID
     */
    void apply(Long studentId, Long topicId);

    /**
     * 审核选题申报
     * @param id 申报ID
     * @param status 审核状态：1通过 2驳回
     * @param rejectReason 驳回原因
     */
    void audit(Long id, Integer status, String rejectReason);

    /**
     * 分页查询选题申报列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param studentId 学生ID
     * @param teacherId 教师ID
     * @param status 状态
     * @param studentName 学生姓名（模糊查询）
     * @return 分页结果
     */
    PageResult<TopicApplication> findList(Integer pageNum, Integer pageSize,
                                          Long studentId, Long teacherId,
                                          Integer status, String studentName);

    /**
     * 根据ID查询选题申报
     * @param id 申报ID
     * @return 申报信息
     */
    TopicApplication findById(Long id);

    /**
     * 导师指导学生数量TOP10
     */
    java.util.List<java.util.Map<String, Object>> countByTeacherTop10();
}
