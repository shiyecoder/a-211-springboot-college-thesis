package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.College;
import com.thesis.entity.Major;
import com.thesis.entity.TopicType;
import com.thesis.service.CollegeService;
import com.thesis.service.MajorService;
import com.thesis.service.TopicTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 基础数据管理控制器 - 学院、专业、课题类型
 */
@RestController
@RequestMapping("/api")
public class BaseDataController {

    @Autowired
    private CollegeService collegeService;
    @Autowired
    private MajorService majorService;
    @Autowired
    private TopicTypeService topicTypeService;

    // ============ 学院管理 ============

    /** 查询所有学院（下拉框用） */
    @GetMapping("/college/all")
    public Result<List<College>> allColleges() {
        return Result.success(collegeService.findAll());
    }

    /** 分页查询学院列表 */
    @GetMapping("/college/list")
    public Result<PageResult<College>> collegeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(collegeService.findList(pageNum, pageSize));
    }

    /** 新增学院 */
    @PostMapping("/college")
    public Result<?> insertCollege(@RequestBody College college) {
        collegeService.insert(college);
        return Result.success("新增成功");
    }

    /** 更新学院 */
    @PutMapping("/college")
    public Result<?> updateCollege(@RequestBody College college) {
        collegeService.update(college);
        return Result.success("更新成功");
    }

    /** 删除学院 */
    @DeleteMapping("/college/{id}")
    public Result<?> deleteCollege(@PathVariable Long id) {
        collegeService.delete(id);
        return Result.success("删除成功");
    }

    // ============ 专业管理 ============

    /** 根据学院ID查询专业（下拉框用） */
    @GetMapping("/major/college/{collegeId}")
    public Result<List<Major>> majorsByCollege(@PathVariable Long collegeId) {
        return Result.success(majorService.findByCollegeId(collegeId));
    }

    /** 分页查询专业列表 */
    @GetMapping("/major/list")
    public Result<PageResult<Major>> majorList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String majorName,
            @RequestParam(required = false) Long collegeId) {
        return Result.success(majorService.findList(pageNum, pageSize, majorName, collegeId));
    }

    /** 新增专业 */
    @PostMapping("/major")
    public Result<?> insertMajor(@RequestBody Major major) {
        majorService.insert(major);
        return Result.success("新增成功");
    }

    /** 更新专业 */
    @PutMapping("/major")
    public Result<?> updateMajor(@RequestBody Major major) {
        majorService.update(major);
        return Result.success("更新成功");
    }

    /** 删除专业 */
    @DeleteMapping("/major/{id}")
    public Result<?> deleteMajor(@PathVariable Long id) {
        majorService.delete(id);
        return Result.success("删除成功");
    }

    // ============ 课题类型管理 ============

    /** 查询所有课题类型 */
    @GetMapping("/topicType/all")
    public Result<List<TopicType>> allTopicTypes() {
        return Result.success(topicTypeService.findAll());
    }

    /** 分页查询课题类型列表 */
    @GetMapping("/topicType/list")
    public Result<PageResult<TopicType>> topicTypeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(topicTypeService.findList(pageNum, pageSize));
    }

    /** 新增课题类型 */
    @PostMapping("/topicType")
    public Result<?> insertTopicType(@RequestBody TopicType topicType) {
        topicTypeService.insert(topicType);
        return Result.success("新增成功");
    }

    /** 更新课题类型 */
    @PutMapping("/topicType")
    public Result<?> updateTopicType(@RequestBody TopicType topicType) {
        topicTypeService.update(topicType);
        return Result.success("更新成功");
    }

    /** 删除课题类型 */
    @DeleteMapping("/topicType/{id}")
    public Result<?> deleteTopicType(@PathVariable Long id) {
        topicTypeService.delete(id);
        return Result.success("删除成功");
    }
}
