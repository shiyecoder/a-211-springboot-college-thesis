package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.PlagiarismCheck;
import com.thesis.mapper.PlagiarismCheckMapper;
import com.thesis.service.PlagiarismCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 查重检测服务实现类
 */
@Service
public class PlagiarismCheckServiceImpl implements PlagiarismCheckService {

    @Autowired
    private PlagiarismCheckMapper plagiarismCheckMapper;

    /**
     * 分页查询查重记录列表
     */
    @Override
    public PageResult<PlagiarismCheck> findList(Integer pageNum, Integer pageSize,
                                                Long studentId, Integer status, String studentName) {
        PageHelper.startPage(pageNum, pageSize);
        List<PlagiarismCheck> list = plagiarismCheckMapper.findList(studentId, status, studentName);
        PageInfo<PlagiarismCheck> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询查重记录
     */
    @Override
    public PlagiarismCheck findById(Long id) {
        return plagiarismCheckMapper.findById(id);
    }

    @Override
    public PlagiarismCheck findByDocumentId(Long documentId) {
        return plagiarismCheckMapper.findByDocumentId(documentId);
    }

    /**
     * 新增查重记录，初始状态为待检测
     */
    @Override
    public void insert(PlagiarismCheck check) {
        if (check.getStatus() == null) {
            check.setStatus(0); // 待检测
        }
        check.setCreateTime(new Date());
        plagiarismCheckMapper.insert(check);
    }

    /**
     * 更新查重记录（填写检测结果）
     */
    @Override
    public void update(PlagiarismCheck check) {
        plagiarismCheckMapper.update(check);
    }

    /**
     * 删除查重记录
     */
    @Override
    public void delete(Long id) {
        plagiarismCheckMapper.deleteById(id);
    }

    /**
     * 统计查重状态分布（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByStatus() {
        return plagiarismCheckMapper.countByStatus();
    }
}
