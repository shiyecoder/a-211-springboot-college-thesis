package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.DefenseRecord;
import com.thesis.mapper.DefenseRecordMapper;
import com.thesis.service.DefenseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 答辩记录服务实现类
 */
@Service
public class DefenseRecordServiceImpl implements DefenseRecordService {

    @Autowired
    private DefenseRecordMapper defenseRecordMapper;

    /**
     * 分页查询答辩记录列表，支持多条件筛选
     */
    @Override
    public PageResult<DefenseRecord> findList(Integer pageNum, Integer pageSize,
                                              Long studentId, Long defenseGroupId,
                                              Integer status, String studentName) {
        PageHelper.startPage(pageNum, pageSize);
        List<DefenseRecord> list = defenseRecordMapper.findList(studentId, defenseGroupId, status, studentName);
        PageInfo<DefenseRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询答辩记录
     */
    @Override
    public DefenseRecord findById(Long id) {
        return defenseRecordMapper.findById(id);
    }

    /**
     * 根据学生ID查询答辩记录
     */
    @Override
    public DefenseRecord findByStudentId(Long studentId) {
        return defenseRecordMapper.findByStudentId(studentId);
    }

    /**
     * 新增答辩记录，初始状态为待答辩
     */
    @Override
    public void insert(DefenseRecord record) {
        record.setStatus(0); // 待答辩
        record.setCreateTime(new Date());
        defenseRecordMapper.insert(record);
    }

    /**
     * 更新答辩记录（录入成绩和评语）
     */
    @Override
    public void update(DefenseRecord record) {
        defenseRecordMapper.update(record);
    }

    /**
     * 删除答辩记录
     */
    @Override
    public void delete(Long id) {
        defenseRecordMapper.deleteById(id);
    }

    /**
     * 统计成绩分布（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByScoreRange() {
        return defenseRecordMapper.countByScoreRange();
    }
}
