package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.DefenseRecord;
import java.util.List;
import java.util.Map;

/**
 * 答辩记录服务接口
 */
public interface DefenseRecordService {

    /**
     * 分页查询答辩记录列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param studentId 学生ID
     * @param defenseGroupId 答辩分组ID
     * @param status 状态
     * @param studentName 学生姓名（模糊查询）
     * @return 分页结果
     */
    PageResult<DefenseRecord> findList(Integer pageNum, Integer pageSize,
                                       Long studentId, Long defenseGroupId,
                                       Integer status, String studentName);

    /**
     * 根据ID查询答辩记录
     * @param id 记录ID
     * @return 答辩记录
     */
    DefenseRecord findById(Long id);

    /**
     * 根据学生ID查询答辩记录
     * @param studentId 学生ID
     * @return 答辩记录
     */
    DefenseRecord findByStudentId(Long studentId);

    /**
     * 新增答辩记录
     * @param record 答辩记录信息
     */
    void insert(DefenseRecord record);

    /**
     * 更新答辩记录（录入成绩）
     * @param record 答辩记录信息
     */
    void update(DefenseRecord record);

    /**
     * 删除答辩记录
     * @param id 记录ID
     */
    void delete(Long id);

    /**
     * 统计成绩分布
     * @return 统计结果
     */
    List<Map<String, Object>> countByScoreRange();
}
