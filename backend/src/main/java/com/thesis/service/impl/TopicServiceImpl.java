package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.Topic;
import com.thesis.mapper.TopicMapper;
import com.thesis.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 课题服务实现类
 */
@Service
public class TopicServiceImpl implements TopicService {

    @Autowired
    private TopicMapper topicMapper;

    /**
     * 分页查询课题列表，支持多条件筛选
     */
    @Override
    public PageResult<Topic> findList(Integer pageNum, Integer pageSize,
                                      String title, Long topicTypeId, Long teacherId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Topic> list = topicMapper.findList(title, topicTypeId, teacherId, status);
        PageInfo<Topic> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 分页查询可选课题（已审核通过且名额未满）
     */
    @Override
    public PageResult<Topic> findAvailable(Integer pageNum, Integer pageSize,
                                           String title, Long topicTypeId, String teacherName) {
        PageHelper.startPage(pageNum, pageSize);
        List<Topic> list = topicMapper.findAvailable(title, topicTypeId, teacherName);
        PageInfo<Topic> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询课题
     */
    @Override
    public Topic findById(Long id) {
        return topicMapper.findById(id);
    }

    /**
     * 新增课题，初始状态为待审核
     */
    @Override
    public void insert(Topic topic) {
        topic.setCurrentStudents(0);
        topic.setStatus(0); // 待审核
        topic.setCreateTime(new Date());
        topic.setUpdateTime(new Date());
        topicMapper.insert(topic);
    }

    /**
     * 更新课题信息
     */
    @Override
    public void update(Topic topic) {
        topic.setUpdateTime(new Date());
        topicMapper.update(topic);
    }

    /**
     * 删除课题
     */
    @Override
    public void delete(Long id) {
        topicMapper.deleteById(id);
    }

    /**
     * 审核课题：设置审核状态和审核意见
     */
    @Override
    public void audit(Long id, Integer status, String auditOpinion) {
        Topic topic = topicMapper.findById(id);
        if (topic == null) {
            throw new RuntimeException("课题不存在");
        }
        topic.setStatus(status);
        topic.setAuditOpinion(auditOpinion);
        topic.setUpdateTime(new Date());
        topicMapper.update(topic);
    }

    /**
     * 统计各类型课题数量（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByType() {
        return topicMapper.countByType();
    }

    /**
     * 统计各学院选题情况（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByCollege() {
        return topicMapper.countByCollege();
    }
}
