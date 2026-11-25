package com.thesis.mapper;

import com.thesis.entity.College;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 学院Mapper接口
 */
@Mapper
public interface CollegeMapper {
    List<College> findAll();
    College findById(@Param("id") Long id);
    int insert(College college);
    int update(College college);
    int deleteById(@Param("id") Long id);
}
