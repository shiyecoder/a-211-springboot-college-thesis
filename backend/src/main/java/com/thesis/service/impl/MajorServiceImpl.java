package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.Major;
import com.thesis.mapper.MajorMapper;
import com.thesis.service.MajorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 专业服务实现类
 */
@Service
public class MajorServiceImpl implements MajorService {

    @Autowired
    private MajorMapper majorMapper;

    /**
     * 分页查询专业列表，支持按名称和学院筛选
     */
    @Override
    public PageResult<Major> findList(Integer pageNum, Integer pageSize, String majorName, Long collegeId) {
        PageHelper.startPage(pageNum, pageSize);
        List<Major> list = majorMapper.findAll(majorName, collegeId);
        PageInfo<Major> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询专业
     */
    @Override
    public Major findById(Long id) {
        return majorMapper.findById(id);
    }

    /**
     * 根据学院ID查询专业列表（不分页，用于下拉选择）
     */
    @Override
    public List<Major> findByCollegeId(Long collegeId) {
        return majorMapper.findByCollegeId(collegeId);
    }

    /**
     * 新增专业
     */
    @Override
    public void insert(Major major) {
        major.setCreateTime(new Date());
        majorMapper.insert(major);
    }

    /**
     * 更新专业
     */
    @Override
    public void update(Major major) {
        majorMapper.update(major);
    }

    /**
     * 删除专业
     */
    @Override
    public void delete(Long id) {
        majorMapper.deleteById(id);
    }
}
