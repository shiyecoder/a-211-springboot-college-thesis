package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.Topic;
import com.thesis.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 课题管理控制器
 */
@RestController
@RequestMapping("/api/topic")
public class TopicController {

    @Autowired
    private TopicService topicService;

    /** 分页查询课题列表 */
    @GetMapping("/list")
    public Result<PageResult<Topic>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long topicTypeId,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Integer status) {
        return Result.success(topicService.findList(pageNum, pageSize, title, topicTypeId, teacherId, status));
    }

    /** 查询可选课题（学生选题用） */
    @GetMapping("/available")
    public Result<PageResult<Topic>> available(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long topicTypeId,
            @RequestParam(required = false) String teacherName) {
        return Result.success(topicService.findAvailable(pageNum, pageSize, title, topicTypeId, teacherName));
    }

    /** 查询教师自己发布的课题 */
    @GetMapping("/my")
    public Result<PageResult<Topic>> myTopics(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long topicTypeId,
            HttpServletRequest request) {
        Long teacherId = (Long) request.getAttribute("userId");
        return Result.success(topicService.findList(pageNum, pageSize, title, topicTypeId, teacherId, null));
    }

    /** 根据ID查询课题详情 */
    @GetMapping("/{id}")
    public Result<Topic> findById(@PathVariable Long id) {
        return Result.success(topicService.findById(id));
    }

    /** 新增课题（教师发布） */
    @PostMapping
    public Result<?> insert(@RequestBody Topic topic, HttpServletRequest request) {
        Long teacherId = (Long) request.getAttribute("userId");
        topic.setTeacherId(teacherId);
        topic.setStatus(0); // 默认待审核
        topicService.insert(topic);
        return Result.success("课题发布成功，等待管理员审核");
    }

    /** 更新课题 */
    @PutMapping
    public Result<?> update(@RequestBody Topic topic) {
        topicService.update(topic);
        return Result.success("更新成功");
    }

    /** 删除课题 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        topicService.delete(id);
        return Result.success("删除成功");
    }

    /** 审核课题（管理员） */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        String auditOpinion = params.get("auditOpinion") != null ? params.get("auditOpinion").toString() : "";
        topicService.audit(id, status, auditOpinion);
        return Result.success("审核完成");
    }

    /** 统计各类型课题数量 */
    @GetMapping("/count/type")
    public Result<List<Map<String, Object>>> countByType() {
        return Result.success(topicService.countByType());
    }

    /** 统计各学院选题情况 */
    @GetMapping("/count/college")
    public Result<List<Map<String, Object>>> countByCollege() {
        return Result.success(topicService.countByCollege());
    }
}
