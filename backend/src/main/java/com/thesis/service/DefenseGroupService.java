package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.DefenseGroup;
import java.util.List;

/**
 * 答辩分组服务接口
 */
public interface DefenseGroupService {

    /**
     * 分页查询答辩分组列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<DefenseGroup> findList(Integer pageNum, Integer pageSize);

    /**
     * 查询所有答辩分组（不分页，用于下拉选择）
     * @return 答辩分组列表
     */
    List<DefenseGroup> findAll();

    /**
     * 根据ID查询答辩分组
     * @param id 分组ID
     * @return 答辩分组信息
     */
    DefenseGroup findById(Long id);

    /**
     * 新增答辩分组
     * @param group 答辩分组信息
     */
    void insert(DefenseGroup group);

    /**
     * 更新答辩分组
     * @param group 答辩分组信息
     */
    void update(DefenseGroup group);

    /**
     * 删除答辩分组
     * @param id 分组ID
     */
    void delete(Long id);
}
