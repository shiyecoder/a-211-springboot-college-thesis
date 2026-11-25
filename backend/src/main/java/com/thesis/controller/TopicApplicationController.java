package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.TopicApplication;
import com.thesis.service.TopicApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 选题申报控制器
 */
@RestController
@RequestMapping("/api/topicApplication")
public class TopicApplicationController {

    @Autowired
    private TopicApplicationService topicApplicationService;

    /** 学生申请选题 */
    @PostMapping("/apply")
    public Result<?> apply(@RequestBody Map<String, Long> params, HttpServletRequest request) {
        try {
            Long studentId = (Long) request.getAttribute("userId");
            Long topicId = params.get("topicId");
            topicApplicationService.apply(studentId, topicId);
            return Result.success("选题申报成功，请等待审核");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 查询学生自己的申报记录 */
    @GetMapping("/my")
    public Result<PageResult<TopicApplication>> myApplications(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("userId");
        return Result.success(topicApplicationService.findList(pageNum, pageSize, studentId, null, status, null));
    }

    /** 查询教师需审核的选题申报 */
    @GetMapping("/teacher")
    public Result<PageResult<TopicApplication>> teacherApplications(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String studentName,
            HttpServletRequest request) {
        Long teacherId = (Long) request.getAttribute("userId");
        return Result.success(topicApplicationService.findList(pageNum, pageSize, null, teacherId, status, studentName));
    }

    /** 查询所有选题申报记录（管理员） */
    @GetMapping("/list")
    public Result<PageResult<TopicApplication>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String studentName) {
        return Result.success(topicApplicationService.findList(pageNum, pageSize, null, null, status, studentName));
    }

    /** 审核选题申报 */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = Integer.valueOf(params.get("status").toString());
            String rejectReason = params.get("rejectReason") != null ? params.get("rejectReason").toString() : "";
            topicApplicationService.audit(id, status, rejectReason);
            return Result.success("审核完成");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 导师指导学生数量TOP10统计 */
    @GetMapping("/count/teacher")
    public Result<List<Map<String, Object>>> countByTeacherTop10() {
        return Result.success(topicApplicationService.countByTeacherTop10());
    }
}
