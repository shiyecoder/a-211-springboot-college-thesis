package com.thesis.mapper;

import com.thesis.entity.PlagiarismCheck;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 查重记录Mapper接口
 */
@Mapper
public interface PlagiarismCheckMapper {
    List<PlagiarismCheck> findList(@Param("studentId") Long studentId,
                                   @Param("status") Integer status,
                                   @Param("studentName") String studentName);

    PlagiarismCheck findById(@Param("id") Long id);
    PlagiarismCheck findByDocumentId(@Param("documentId") Long documentId);
    int insert(PlagiarismCheck check);
    int update(PlagiarismCheck check);
    int deleteById(@Param("id") Long id);

    /** 统计查重结果分布 */
    List<Map<String, Object>> countByStatus();
}
