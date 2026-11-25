package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.Document;
import com.thesis.entity.PlagiarismCheck;
import com.thesis.service.DocumentService;
import com.thesis.service.PlagiarismCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 查重管理控制器
 */
@RestController
@RequestMapping("/api/plagiarism")
public class PlagiarismCheckController {

    @Autowired
    private PlagiarismCheckService plagiarismCheckService;

    @Autowired
    private DocumentService documentService;

    /** 提交查重申请 */
    @PostMapping
    public Result<?> submit(@RequestBody PlagiarismCheck check, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("userId");
        Long roleId = (Long) request.getAttribute("roleId");

        if (roleId == null || roleId.intValue() != 3) {
            return Result.error("仅学生可提交查重申请");
        }

        if (check.getDocumentId() == null) {
            return Result.error("请选择文档");
        }

        Document document = documentService.findById(check.getDocumentId());
        if (document == null) {
            return Result.error("所选文档不存在");
        }

        if (!currentUserId.equals(document.getStudentId())) {
            return Result.error("只能为自己的文档提交查重申请");
        }

        PlagiarismCheck existingCheck = plagiarismCheckService.findByDocumentId(check.getDocumentId());
        if (existingCheck != null) {
            return Result.error("该文档已提交过查重申请，请勿重复申请");
        }

        check.setStudentId(document.getStudentId());
        check.setStatus(0);
        check.setSimilarityRate(null);
        check.setReportPath(null);
        check.setCheckTime(null);
        plagiarismCheckService.insert(check);
        return Result.success("查重申请提交成功");
    }

    /** 查询学生自己的查重记录 */
    @GetMapping("/my")
    public Result<PageResult<PlagiarismCheck>> myChecks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("userId");
        return Result.success(plagiarismCheckService.findList(pageNum, pageSize, studentId, status, null));
    }

    /** 查询所有查重记录（管理员/教师） */
    @GetMapping("/list")
    public Result<PageResult<PlagiarismCheck>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String studentName,
            HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        if (roleId != null && roleId.intValue() == 3) {
            return Result.error("无权查看全部查重记录");
        }
        return Result.success(plagiarismCheckService.findList(pageNum, pageSize, null, status, studentName));
    }

    /** 更新查重结果（管理员录入） */
    @PutMapping
    public Result<?> update(@RequestBody PlagiarismCheck check, HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        if (roleId != null && roleId.intValue() == 3) {
            return Result.error("学生不能处理查重申请");
        }
        plagiarismCheckService.update(check);
        return Result.success("更新成功");
    }

    /** 删除查重记录 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        Long roleId = (Long) request.getAttribute("roleId");
        if (roleId != null && roleId.intValue() == 3) {
            return Result.error("学生不能删除查重记录");
        }
        plagiarismCheckService.delete(id);
        return Result.success("删除成功");
    }

    /** 查询查重结果统计 */
    @GetMapping("/count/status")
    public Result<List<Map<String, Object>>> countByStatus() {
        return Result.success(plagiarismCheckService.countByStatus());
    }
}
