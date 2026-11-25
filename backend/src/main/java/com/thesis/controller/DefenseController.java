package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.DefenseGroup;
import com.thesis.entity.DefenseRecord;
import com.thesis.service.DefenseGroupService;
import com.thesis.service.DefenseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 答辩管理控制器
 */
@RestController
@RequestMapping("/api/defense")
public class DefenseController {

    @Autowired
    private DefenseGroupService defenseGroupService;
    @Autowired
    private DefenseRecordService defenseRecordService;

    // ============ 答辩分组 ============

    /** 分页查询答辩分组列表 */
    @GetMapping("/group/list")
    public Result<PageResult<DefenseGroup>> groupList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(defenseGroupService.findList(pageNum, pageSize));
    }

    /** 查询所有答辩分组（下拉用） */
    @GetMapping("/group/all")
    public Result<List<DefenseGroup>> allGroups() {
        return Result.success(defenseGroupService.findAll());
    }

    /** 根据ID查询答辩分组 */
    @GetMapping("/group/{id}")
    public Result<DefenseGroup> findGroupById(@PathVariable Long id) {
        return Result.success(defenseGroupService.findById(id));
    }

    /** 新增答辩分组 */
    @PostMapping("/group")
    public Result<?> insertGroup(@RequestBody DefenseGroup group) {
        defenseGroupService.insert(group);
        return Result.success("新增成功");
    }

    /** 更新答辩分组 */
    @PutMapping("/group")
    public Result<?> updateGroup(@RequestBody DefenseGroup group) {
        defenseGroupService.update(group);
        return Result.success("更新成功");
    }

    /** 删除答辩分组 */
    @DeleteMapping("/group/{id}")
    public Result<?> deleteGroup(@PathVariable Long id) {
        defenseGroupService.delete(id);
        return Result.success("删除成功");
    }

    // ============ 答辩记录 ============

    /** 分页查询答辩记录列表 */
    @GetMapping("/record/list")
    public Result<PageResult<DefenseRecord>> recordList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long defenseGroupId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String studentName) {
        return Result.success(defenseRecordService.findList(pageNum, pageSize, null, defenseGroupId, status, studentName));
    }

    /** 查询学生自己的答辩记录 */
    @GetMapping("/record/my")
    public Result<DefenseRecord> myRecord(HttpServletRequest request) {
        Long studentId = (Long) request.getAttribute("userId");
        return Result.success(defenseRecordService.findByStudentId(studentId));
    }

    /** 新增答辩记录 */
    @PostMapping("/record")
    public Result<?> insertRecord(@RequestBody DefenseRecord record) {
        record.setStatus(0); // 待答辩
        defenseRecordService.insert(record);
        return Result.success("新增成功");
    }

    /** 更新答辩记录（填写成绩和评语） */
    @PutMapping("/record")
    public Result<?> updateRecord(@RequestBody DefenseRecord record) {
        defenseRecordService.update(record);
        return Result.success("更新成功");
    }

    /** 删除答辩记录 */
    @DeleteMapping("/record/{id}")
    public Result<?> deleteRecord(@PathVariable Long id) {
        defenseRecordService.delete(id);
        return Result.success("删除成功");
    }

    /** 统计成绩分布 */
    @GetMapping("/record/count/score")
    public Result<List<Map<String, Object>>> countByScoreRange() {
        return Result.success(defenseRecordService.countByScoreRange());
    }
}
