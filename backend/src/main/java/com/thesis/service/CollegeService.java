package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.College;
import java.util.List;

/**
 * 学院服务接口
 */
public interface CollegeService {

    /**
     * 分页查询学院列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<College> findList(Integer pageNum, Integer pageSize);

    /**
     * 查询所有学院（不分页，用于下拉选择）
     * @return 学院列表
     */
    List<College> findAll();

    /**
     * 根据ID查询学院
     * @param id 学院ID
     * @return 学院信息
     */
    College findById(Long id);

    /**
     * 新增学院
     * @param college 学院信息
     */
    void insert(College college);

    /**
     * 更新学院
     * @param college 学院信息
     */
    void update(College college);

    /**
     * 删除学院
     * @param id 学院ID
     */
    void delete(Long id);
}
