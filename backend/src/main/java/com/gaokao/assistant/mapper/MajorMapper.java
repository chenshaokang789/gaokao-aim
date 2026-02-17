package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MajorMapper {
    List<Entities.CollegeMajor> listByCollege(@Param("collegeId") Long collegeId);

    void insertMajor(Entities.Major major);

    Entities.Major findByNameStd(@Param("nameStd") String nameStd);

    void insertCollegeMajor(Entities.CollegeMajor collegeMajor);

    Entities.CollegeMajor findCollegeMajorByCollegeAndMajor(@Param("collegeId") Long collegeId, @Param("majorId") Long majorId);
}
