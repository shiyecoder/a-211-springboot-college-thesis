package com.thesis.mapper;

import com.thesis.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    /** 根据用户名查询用户 */
    User findByUsername(@Param("username") String username);

    /** 根据ID查询用户 */
    User findById(@Param("id") Long id);

    /** 查询用户列表（支持条件筛选） */
    List<User> findList(@Param("realName") String realName,
                        @Param("studentNo") String studentNo,
                        @Param("teacherNo") String teacherNo,
                        @Param("collegeId") Long collegeId,
                        @Param("majorId") Long majorId,
                        @Param("roleId") Long roleId);

    /** 新增用户 */
    int insert(User user);

    /** 更新用户信息 */
    int update(User user);

    /** 删除用户 */
    int deleteById(@Param("id") Long id);

    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /** 统计各学院学生数量 */
    List<Map<String, Object>> countByCollege();

    /** 查询教师列表（用于下拉选择） */
    List<User> findTeachers();
}
