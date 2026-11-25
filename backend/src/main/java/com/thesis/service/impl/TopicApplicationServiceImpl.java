package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.Topic;
import com.thesis.entity.TopicApplication;
import com.thesis.mapper.TopicApplicationMapper;
import com.thesis.mapper.TopicMapper;
import com.thesis.service.TopicApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 选题申报服务实现类
 */
@Service
public class TopicApplicationServiceImpl implements TopicApplicationService {

    @Autowired
    private TopicApplicationMapper topicApplicationMapper;

    @Autowired
    private TopicMapper topicMapper;

    /**
     * 学生申请选题
     * 校验逻辑：
     * 1. 检查是否已有通过的选题（每人限选一题）
     * 2. 检查是否已对该课题提交过申报
     * 3. 检查课题名额是否已满
     */
    @Override
    public void apply(Long studentId, Long topicId) {
        // 检查学生是否已有待审核或已通过的申报
        TopicApplication active = topicApplicationMapper.findActiveByStudent(studentId);
        if (active != null) {
            if (active.getStatus() != null && active.getStatus() == 1) {
                throw new RuntimeException("您已有通过的选题，不可重复申报");
            }
            throw new RuntimeException("您已有待审核的选题申报，请等待审核后再操作");
        }
        // 检查是否已对该课题提交过申报
        TopicApplication existing = topicApplicationMapper.findByStudentAndTopic(studentId, topicId);
        if (existing != null) {
            throw new RuntimeException("您已申报过该课题，请勿重复申报");
        }
        // 检查课题名额是否已满
        Topic topic = topicMapper.findById(topicId);
        if (topic == null) {
            throw new RuntimeException("课题不存在");
        }
        if (topic.getCurrentStudents() >= topic.getMaxStudents()) {
            throw new RuntimeException("该课题名额已满");
        }
        // 创建申报记录
        TopicApplication application = new TopicApplication();
        application.setStudentId(studentId);
        application.setTopicId(topicId);
        application.setStatus(0); // 待审核
        application.setCreateTime(new Date());
        application.setUpdateTime(new Date());
        topicApplicationMapper.insert(application);
    }

    /**
     * 审核选题申报
     * 当审核通过时，需要增加课题的已选人数
     */
    @Override
    @Transactional
    public void audit(Long id, Integer status, String rejectReason) {
        TopicApplication application = topicApplicationMapper.findById(id);
        if (application == null) {
            throw new RuntimeException("申报记录不存在");
        }
        Integer oldStatus = application.getStatus();
        application.setStatus(status);
        application.setRejectReason(rejectReason);
        application.setUpdateTime(new Date());
        topicApplicationMapper.update(application);

        // 审核通过时，增加课题已选人数
        if (status == 1) {
            topicMapper.incrementCurrentStudents(application.getTopicId());
        }
        // 驳回已通过的申请时，减少课题已选人数
        if (status == 2 && oldStatus != null && oldStatus == 1) {
            topicMapper.decrementCurrentStudents(application.getTopicId());
        }
    }

    /**
     * 分页查询选题申报列表
     */
    @Override
    public PageResult<TopicApplication> findList(Integer pageNum, Integer pageSize,
                                                 Long studentId, Long teacherId,
                                                 Integer status, String studentName) {
        PageHelper.startPage(pageNum, pageSize);
        List<TopicApplication> list = topicApplicationMapper.findList(studentId, teacherId, status, studentName);
        PageInfo<TopicApplication> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询选题申报
     */
    @Override
    public TopicApplication findById(Long id) {
        return topicApplicationMapper.findById(id);
    }

    @Override
    public List<Map<String, Object>> countByTeacherTop10() {
        return topicApplicationMapper.countByTeacherTop10();
    }
}
