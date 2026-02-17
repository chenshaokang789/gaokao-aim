package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CollegeMapper {
    List<Entities.College> listByUniversity(@Param("universityId") Long universityId);

    Entities.College findById(@Param("id") Long id);

    List<Entities.CollegeMajor> findMajorsByCollegeId(@Param("collegeId") Long collegeId);

    void insert(Entities.College college);

    Entities.College findByNameAndUniversityId(@Param("name") String name, @Param("universityId") Long universityId);

    void update(Entities.College college);

    void delete(@Param("id") Long id);

    List<Entities.CollegeView> listAdmin(@Param("keyword") String keyword);
}
