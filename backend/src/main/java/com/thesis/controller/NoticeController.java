package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.Notice;
import com.thesis.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /** 分页查询公告列表 */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        return Result.success(noticeService.findList(pageNum, pageSize, title));
    }

    /** 根据ID查询公告 */
    @GetMapping("/{id}")
    public Result<Notice> findById(@PathVariable Long id) {
        return Result.success(noticeService.findById(id));
    }

    /** 新增公告 */
    @PostMapping
    public Result<?> insert(@RequestBody Notice notice, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        notice.setPublisherId(userId);
        noticeService.insert(notice);
        return Result.success("发布成功");
    }

    /** 更新公告 */
    @PutMapping
    public Result<?> update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success("更新成功");
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.success("删除成功");
    }
}
