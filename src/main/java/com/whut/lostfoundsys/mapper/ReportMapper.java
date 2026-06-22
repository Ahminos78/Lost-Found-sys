package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ReportMapper {
    int insert(Report report);
    Report selectById(@Param("id") Long id);
    List<Report> selectPending(@Param("offset") int offset, @Param("size") int size);
    long countPending();
    int handleReport(@Param("id") Long id, @Param("status") String status,
                     @Param("handledBy") Long handledBy, @Param("comment") String comment);
}
