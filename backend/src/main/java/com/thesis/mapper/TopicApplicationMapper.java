package com.thesis.mapper;

import com.thesis.entity.TopicApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 选题申报Mapper接口
 */
@Mapper
public interface TopicApplicationMapper {
    /** 查询申报列表 */
    List<TopicApplication> findList(@Param("studentId") Long studentId,
                                    @Param("teacherId") Long teacherId,
                                    @Param("status") Integer status,
                                    @Param("studentName") String studentName);

    TopicApplication findById(@Param("id") Long id);

    /** 查询学生是否已对某课题申报 */
    TopicApplication findByStudentAndTopic(@Param("studentId") Long studentId, @Param("topicId") Long topicId);

    /** 查询学生已通过的申报 */
    TopicApplication findApprovedByStudent(@Param("studentId") Long studentId);

    /** 查询学生待审核或已通过的申报 */
    TopicApplication findActiveByStudent(@Param("studentId") Long studentId);

    int insert(TopicApplication application);

    /** 导师指导学生数量TOP10 */
    List<java.util.Map<String, Object>> countByTeacherTop10();
    int update(TopicApplication application);
    int deleteById(@Param("id") Long id);
}
