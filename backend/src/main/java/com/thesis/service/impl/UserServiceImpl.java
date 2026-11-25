package com.thesis.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.thesis.common.PageResult;
import com.thesis.entity.User;
import com.thesis.mapper.UserMapper;
import com.thesis.service.UserService;
import com.thesis.util.JwtUtil;
import com.thesis.util.ShaUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录：验证用户名和密码，生成JWT Token
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 校验密码（SHA-256加密后比对）
        if (!ShaUtil.sha256(password).equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleId());
        // 构建返回结果，不包含密码
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        user.setPassword(null);
        result.put("user", user);
        return result;
    }

    /**
     * 学生注册：默认角色为学生，密码加密存储
     */
    @Override
    public void register(User user) {
        // 检查用户名是否已存在
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码SHA-256加密
        user.setPassword(ShaUtil.sha256(user.getPassword()));
        // 默认角色为学生（角色ID=3）
        if (user.getRoleId() == null) {
            user.setRoleId(3L);
        }
        // 默认启用状态
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        userMapper.insert(user);
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    /**
     * 分页查询用户列表，使用PageHelper进行分页
     */
    @Override
    public PageResult<User> findList(Integer pageNum, Integer pageSize, String realName,
                                     String studentNo, String teacherNo,
                                     Long collegeId, Long majorId, Long roleId) {
        // 开启分页
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.findList(realName, studentNo, teacherNo, collegeId, majorId, roleId);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 新增用户，密码加密存储
     */
    @Override
    public void insert(User user) {
        // 检查用户名唯一性
        User existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 密码加密
        user.setPassword(ShaUtil.sha256(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        userMapper.insert(user);
    }

    /**
     * 更新用户信息（不更新密码）
     */
    @Override
    public void update(User user) {
        user.setUpdateTime(new Date());
        userMapper.update(user);
    }

    /**
     * 删除用户
     */
    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }

    /**
     * 修改密码：先验证旧密码是否正确
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 校验旧密码
        if (!ShaUtil.sha256(oldPassword).equals(user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        // 更新为新密码（加密存储）
        userMapper.updatePassword(id, ShaUtil.sha256(newPassword));
    }

    /**
     * 更新用户头像
     */
    @Override
    public void updateAvatar(Long id, String avatar) {
        userMapper.updateAvatar(id, avatar);
    }

    /**
     * 统计各学院学生数量（用于图表展示）
     */
    @Override
    public List<Map<String, Object>> countByCollege() {
        return userMapper.countByCollege();
    }

    /**
     * 查询教师列表（用于下拉选择框）
     */
    @Override
    public List<User> findTeachers() {
        return userMapper.findTeachers();
    }
}
