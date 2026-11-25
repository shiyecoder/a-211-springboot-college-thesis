package com.thesis.mapper;

import com.thesis.entity.TopicType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 课题类型Mapper接口
 */
@Mapper
public interface TopicTypeMapper {
    List<TopicType> findAll();
    TopicType findById(@Param("id") Long id);
    int insert(TopicType topicType);
    int update(TopicType topicType);
    int deleteById(@Param("id") Long id);
}
