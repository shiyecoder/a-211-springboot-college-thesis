package com.thesis.mapper;

import com.thesis.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告Mapper接口
 */
@Mapper
public interface NoticeMapper {
    List<Notice> findList(@Param("title") String title);
    Notice findById(@Param("id") Long id);
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(@Param("id") Long id);
}
