package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CutoffMapper {
    List<Entities.Cutoff> list(@Param("universityId") Long universityId,
                               @Param("collegeId") Long collegeId,
                               @Param("majorId") Long majorId,
                               @Param("province") String province,
                               @Param("year") Integer year,
                               @Param("subjectTrack") String subjectTrack);

    void insert(Entities.Cutoff cutoff);

    void update(Entities.Cutoff cutoff);

    void delete(@Param("id") Long id);

    Entities.Cutoff findById(@Param("id") Long id);

    List<Entities.CutoffView> listAdmin(@Param("keyword") String keyword);
}
