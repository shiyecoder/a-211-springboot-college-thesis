package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.Notice;
import com.thesis.mapper.NoticeMapper;
import com.thesis.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 公告服务实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表，支持按标题模糊查询
     */
    @Override
    public PageResult<Notice> findList(Integer pageNum, Integer pageSize, String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.findList(title);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 根据ID查询公告
     */
    @Override
    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    /**
     * 新增公告
     */
    @Override
    public void insert(Notice notice) {
        notice.setCreateTime(new Date());
        noticeMapper.insert(notice);
    }

    /**
     * 更新公告
     */
    @Override
    public void update(Notice notice) {
        noticeMapper.update(notice);
    }

    /**
     * 删除公告
     */
    @Override
    public void delete(Long id) {
        noticeMapper.deleteById(id);
    }
}
