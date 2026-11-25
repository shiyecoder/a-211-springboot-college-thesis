package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.Topic;
import java.util.List;
import java.util.Map;

/**
 * 课题服务接口
 */
public interface TopicService {

    /**
     * 分页查询课题列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 课题标题（模糊查询）
     * @param topicTypeId 课题类型ID
     * @param teacherId 教师ID
     * @param status 状态
     * @return 分页结果
     */
    PageResult<Topic> findList(Integer pageNum, Integer pageSize,
                               String title, Long topicTypeId, Long teacherId, Integer status);

    /**
     * 查询可选课题列表（已审核通过且有名额）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 课题标题
     * @param topicTypeId 课题类型ID
     * @param teacherName 教师姓名
     * @return 分页结果
     */
    PageResult<Topic> findAvailable(Integer pageNum, Integer pageSize,
                                    String title, Long topicTypeId, String teacherName);

    /**
     * 根据ID查询课题
     * @param id 课题ID
     * @return 课题信息
     */
    Topic findById(Long id);

    /**
     * 新增课题
     * @param topic 课题信息
     */
    void insert(Topic topic);

    /**
     * 更新课题
     * @param topic 课题信息
     */
    void update(Topic topic);

    /**
     * 删除课题
     * @param id 课题ID
     */
    void delete(Long id);

    /**
     * 审核课题
     * @param id 课题ID
     * @param status 审核状态：1通过 2驳回
     * @param auditOpinion 审核意见
     */
    void audit(Long id, Integer status, String auditOpinion);

    /**
     * 统计各类型课题数量
     * @return 统计结果
     */
    List<Map<String, Object>> countByType();

    /**
     * 统计各学院选题情况
     * @return 统计结果
     */
    List<Map<String, Object>> countByCollege();
}
