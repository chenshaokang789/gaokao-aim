package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SearchMapper {
    List<Entities.SearchMajorResult> search(@Param("keyword") String keyword,
                                            @Param("province") String province,
                                            @Param("subjectTrack") String subjectTrack,
                                            @Param("limit") Integer limit,
                                            @Param("offset") Integer offset);
}
