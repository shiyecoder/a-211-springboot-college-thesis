package com.thesis.service;

import com.thesis.common.PageResult;
import com.thesis.entity.User;
import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含token和用户信息的Map
     */
    Map<String, Object> login(String username, String password);

    /**
     * 学生注册
     * @param user 用户信息
     */
    void register(User user);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User findById(Long id);

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param realName 真实姓名（模糊查询）
     * @param studentNo 学号
     * @param teacherNo 工号
     * @param collegeId 学院ID
     * @param majorId 专业ID
     * @param roleId 角色ID
     * @return 分页结果
     */
    PageResult<User> findList(Integer pageNum, Integer pageSize, String realName,
                              String studentNo, String teacherNo,
                              Long collegeId, Long majorId, Long roleId);

    /**
     * 新增用户
     * @param user 用户信息
     */
    void insert(User user);

    /**
     * 更新用户信息
     * @param user 用户信息
     */
    void update(User user);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新头像
     * @param id 用户ID
     * @param avatar 头像路径
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 统计各学院学生数量
     * @return 统计结果列表
     */
    List<Map<String, Object>> countByCollege();

    /**
     * 查询教师列表（用于下拉选择）
     * @return 教师列表
     */
    List<User> findTeachers();
}
