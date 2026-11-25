package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.DefenseGroup;
import com.thesis.mapper.DefenseGroupMapper;
import com.thesis.service.DefenseGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 答辩分组服务实现类
 */
@Service
public class DefenseGroupServiceImpl implements DefenseGroupService {

    @Autowired
    private DefenseGroupMapper defenseGroupMapper;

    /**
     * 分页查询答辩分组列表
     */
    @Override
    public PageResult<DefenseGroup> findList(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<DefenseGroup> list = defenseGroupMapper.findAll();
        PageInfo<DefenseGroup> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 查询所有答辩分组（不分页）
     */
    @Override
    public List<DefenseGroup> findAll() {
        return defenseGroupMapper.findAll();
    }

    /**
     * 根据ID查询答辩分组
     */
    @Override
    public DefenseGroup findById(Long id) {
        return defenseGroupMapper.findById(id);
    }

    /**
     * 新增答辩分组
     */
    @Override
    public void insert(DefenseGroup group) {
        group.setCreateTime(new Date());
        defenseGroupMapper.insert(group);
    }

    /**
     * 更新答辩分组
     */
    @Override
    public void update(DefenseGroup group) {
        defenseGroupMapper.update(group);
    }

    /**
     * 删除答辩分组
     */
    @Override
    public void delete(Long id) {
        defenseGroupMapper.deleteById(id);
    }
}
