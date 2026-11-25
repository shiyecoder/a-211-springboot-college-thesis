package com.thesis.controller;

import com.thesis.common.PageResult;
import com.thesis.common.Result;
import com.thesis.entity.User;
import com.thesis.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 分页查询用户列表 */
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String teacherNo,
            @RequestParam(required = false) Long collegeId,
            @RequestParam(required = false) Long majorId,
            @RequestParam(required = false) Long roleId) {
        PageResult<User> result = userService.findList(pageNum, pageSize, realName, studentNo, teacherNo, collegeId, majorId, roleId);
        return Result.success(result);
    }

    /** 根据ID查询用户 */
    @GetMapping("/{id}")
    public Result<User> findById(@PathVariable Long id) {
        User user = userService.findById(id);
        if (user != null) user.setPassword(null);
        return Result.success(user);
    }

    /** 新增用户 */
    @PostMapping
    public Result<?> insert(@RequestBody User user) {
        try {
            userService.insert(user);
            return Result.success("新增成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新用户信息 */
    @PutMapping
    public Result<?> update(@RequestBody User user) {
        userService.update(user);
        return Result.success("更新成功");
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success("删除成功");
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            userService.updatePassword(userId, params.get("oldPassword"), params.get("newPassword"));
            return Result.success("密码修改成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateAvatar(userId, params.get("avatar"));
        return Result.success("头像更新成功");
    }

    /** 更新个人信息 */
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        userService.update(user);
        return Result.success("个人信息更新成功");
    }

    /** 统计各学院学生数量 */
    @GetMapping("/count/college")
    public Result<List<Map<String, Object>>> countByCollege() {
        return Result.success(userService.countByCollege());
    }

    /** 查询教师列表（下拉框用） */
    @GetMapping("/teachers")
    public Result<List<User>> findTeachers() {
        return Result.success(userService.findTeachers());
    }
}
