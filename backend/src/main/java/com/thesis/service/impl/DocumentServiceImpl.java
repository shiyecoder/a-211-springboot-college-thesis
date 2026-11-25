package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.Document;
import com.thesis.mapper.DocumentMapper;
import com.thesis.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 论文文档服务实现类
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentMapper documentMapper;

    /**
     * 分页查询文档列表，支持按学生、文档类型筛选
     */
    @Override
    public PageResult<Document> findList(Integer pageNum, Integer pageSize,
                                         Long studentId, String docType, String studentName) {
        PageHelper.startPage(pageNum, pageSize);
        List<Document> list = documentMapper.findList(studentId, docType, studentName);
        PageInfo<Document> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询文档
     */
    @Override
    public Document findById(Long id) {
        return documentMapper.findById(id);
    }

    /**
     * 新增文档记录
     */
    @Override
    public void insert(Document document) {
        document.setCreateTime(new Date());
        documentMapper.insert(document);
    }

    /**
     * 删除文档记录
     */
    @Override
    public void delete(Long id) {
        documentMapper.deleteById(id);
    }

    /**
     * 按月统计文档提交数量（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByMonth() {
        return documentMapper.countByMonth();
    }

    /**
     * 按文档类型统计数量（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByDocType() {
        return documentMapper.countByDocType();
    }
}
