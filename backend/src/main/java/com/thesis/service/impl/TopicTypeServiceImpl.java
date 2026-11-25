package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.TopicType;
import com.thesis.mapper.TopicTypeMapper;
import com.thesis.service.TopicTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 课题类型服务实现类
 */
@Service
public class TopicTypeServiceImpl implements TopicTypeService {

    @Autowired
    private TopicTypeMapper topicTypeMapper;

    /**
     * 查询所有课题类型
     */
    @Override
    public List<TopicType> findAll() {
        return topicTypeMapper.findAll();
    }

    /**
     * 分页查询课题类型列表
     */
    @Override
    public PageResult<TopicType> findList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<TopicType> list = topicTypeMapper.findAll();
        PageInfo<TopicType> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询课题类型
     */
    @Override
    public TopicType findById(Long id) {
        return topicTypeMapper.findById(id);
    }

    /**
     * 新增课题类型
     */
    @Override
    public void insert(TopicType topicType) {
        topicType.setCreateTime(new Date());
        topicTypeMapper.insert(topicType);
    }

    /**
     * 更新课题类型
     */
    @Override
    public void update(TopicType topicType) {
        topicTypeMapper.update(topicType);
    }

    /**
     * 删除课题类型
     */
    @Override
    public void delete(Long id) {
        topicTypeMapper.deleteById(id);
    }
}
