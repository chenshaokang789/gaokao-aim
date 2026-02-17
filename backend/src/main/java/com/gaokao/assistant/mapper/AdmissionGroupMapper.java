package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdmissionGroupMapper {
    List<Entities.AdmissionGroup> list(@Param("universityId") Long universityId,
                                       @Param("province") String province,
                                       @Param("year") Integer year);
}
