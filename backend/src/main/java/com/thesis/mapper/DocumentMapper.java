package com.thesis.mapper;

import com.thesis.entity.Document;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 论文文档Mapper接口
 */
@Mapper
public interface DocumentMapper {
    List<Document> findList(@Param("studentId") Long studentId,
                            @Param("docType") String docType,
                            @Param("studentName") String studentName);

    Document findById(@Param("id") Long id);
    int insert(Document document);
    int deleteById(@Param("id") Long id);

    /** 按月统计提交数量 */
    List<Map<String, Object>> countByMonth();

    /** 统计各阶段学生数量 */
    List<Map<String, Object>> countByDocType();
}
