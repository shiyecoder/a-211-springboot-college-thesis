package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.Notice;

/**
 * 公告服务接口
 */
public interface NoticeService {

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 公告标题（模糊查询）
     * @return 分页结果
     */
    PageResult<Notice> findList(Integer pageNum, Integer pageSize, String title);

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    Notice findById(Long id);

    /**
     * 新增公告
     * @param notice 公告信息
     */
    void insert(Notice notice);

    /**
     * 更新公告
     * @param notice 公告信息
     */
    void update(Notice notice);

    /**
     * 删除公告
     * @param id 公告ID
     */
    void delete(Long id);
}
