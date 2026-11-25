package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.Major;
import java.util.List;

/**
 * 专业服务接口
 */
public interface MajorService {

    /**
     * 分页查询专业列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param majorName 专业名称（模糊查询）
     * @param collegeId 学院ID
     * @return 分页结果
     */
    PageResult<Major> findList(Integer pageNum, Integer pageSize, String majorName, Long collegeId);

    /**
     * 根据ID查询专业
     * @param id 专业ID
     * @return 专业信息
     */
    Major findById(Long id);

    /**
     * 根据学院ID查询专业列表（用于下拉选择）
     * @param collegeId 学院ID
     * @return 专业列表
     */
    List<Major> findByCollegeId(Long collegeId);

    /**
     * 新增专业
     * @param major 专业信息
     */
    void insert(Major major);

    /**
     * 更新专业
     * @param major 专业信息
     */
    void update(Major major);

    /**
     * 删除专业
     * @param id 专业ID
     */
    void delete(Long id);
}
