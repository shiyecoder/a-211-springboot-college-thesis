package com.thesis.mapper;

import com.thesis.entity.DefenseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 答辩记录Mapper接口
 */
@Mapper
public interface DefenseRecordMapper {
    List<DefenseRecord> findList(@Param("studentId") Long studentId,
                                 @Param("defenseGroupId") Long defenseGroupId,
                                 @Param("status") Integer status,
                                 @Param("studentName") String studentName);

    DefenseRecord findById(@Param("id") Long id);
    DefenseRecord findByStudentId(@Param("studentId") Long studentId);
    int insert(DefenseRecord record);
    int update(DefenseRecord record);
    int deleteById(@Param("id") Long id);

    /** 统计成绩分布 */
    List<Map<String, Object>> countByScoreRange();
}
