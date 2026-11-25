package com.thesis.mapper;

import com.thesis.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 专业Mapper接口
 */
@Mapper
public interface MajorMapper {
    List<Major> findAll(@Param("majorName") String majorName, @Param("collegeId") Long collegeId);
    Major findById(@Param("id") Long id);
    List<Major> findByCollegeId(@Param("collegeId") Long collegeId);
    int insert(Major major);
    int update(Major major);
    int deleteById(@Param("id") Long id);
}
