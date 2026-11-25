package com.thesis.mapper;

import com.thesis.entity.DefenseGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 答辩分组Mapper接口
 */
@Mapper
public interface DefenseGroupMapper {
    List<DefenseGroup> findAll();
    DefenseGroup findById(@Param("id") Long id);
    int insert(DefenseGroup group);
    int update(DefenseGroup group);
    int deleteById(@Param("id") Long id);
}
