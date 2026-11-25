package com.thesis.mapper;

import com.thesis.entity.Topic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 课题Mapper接口
 */
@Mapper
public interface TopicMapper {
    /** 查询课题列表 */
    List<Topic> findList(@Param("title") String title,
                         @Param("topicTypeId") Long topicTypeId,
                         @Param("teacherId") Long teacherId,
                         @Param("status") Integer status);

    /** 查询已审核通过、且有名额的课题（学生选题用） */
    List<Topic> findAvailable(@Param("title") String title,
                              @Param("topicTypeId") Long topicTypeId,
                              @Param("teacherName") String teacherName);

    Topic findById(@Param("id") Long id);
    int insert(Topic topic);
    int update(Topic topic);
    int deleteById(@Param("id") Long id);

    /** 增加已选人数 */
    int incrementCurrentStudents(@Param("id") Long id);
    /** 减少已选人数 */
    int decrementCurrentStudents(@Param("id") Long id);

    /** 统计各类型课题数量 */
    List<Map<String, Object>> countByType();

    /** 统计各学院选题情况 */
    List<Map<String, Object>> countByCollege();
}
