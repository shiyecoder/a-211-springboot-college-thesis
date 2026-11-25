package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.College;
import com.thesis.mapper.CollegeMapper;
import com.thesis.service.CollegeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 学院服务实现类
 */
@Service
public class CollegeServiceImpl implements CollegeService {

    @Autowired
    private CollegeMapper collegeMapper;

    /**
     * 分页查询学院列表
     */
    @Override
    public PageResult<College> findList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<College> list = collegeMapper.findAll();
        PageInfo<College> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有学院（不分页）
     */
    @Override
    public List<College> findAll() {
        return collegeMapper.findAll();
    }

    /**
     * 根据ID查询学院
     */
    @Override
    public College findById(Long id) {
        return collegeMapper.findById(id);
    }

    /**
     * 新增学院
     */
    @Override
    public void insert(College college) {
        college.setCreateTime(new Date());
        collegeMapper.insert(college);
    }

    /**
     * 更新学院
     */
    @Override
    public void update(College college) {
        collegeMapper.update(college);
    }

    /**
     * 删除学院
     */
    @Override
    public void delete(Long id) {
        collegeMapper.deleteById(id);
    }
}
