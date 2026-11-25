package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.TopicType;
import java.util.List;

/**
 * 课题类型服务接口
 */
public interface TopicTypeService {

    /**
     * 查询所有课题类型
     * @return 课题类型列表
     */
    List<TopicType> findAll();

    /**
     * 分页查询课题类型列表
     */
    PageResult<TopicType> findList(Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询课题类型
     * @param id 类型ID
     * @return 课题类型信息
     */
    TopicType findById(Long id);

    /**
     * 新增课题类型
     * @param topicType 课题类型信息
     */
    void insert(TopicType topicType);

    /**
     * 更新课题类型
     * @param topicType 课题类型信息
     */
    void update(TopicType topicType);

    /**
     * 删除课题类型
     * @param id 类型ID
     */
    void delete(Long id);
}
