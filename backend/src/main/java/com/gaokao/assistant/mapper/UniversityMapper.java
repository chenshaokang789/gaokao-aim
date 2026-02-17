package com.gaokao.assistant.mapper;

import com.gaokao.assistant.model.Entities;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UniversityMapper {
    List<Entities.University> list(@Param("province") String province, @Param("type") String type, @Param("keyword") String keyword);

    void insert(Entities.University university);

    void update(Entities.University university);

    void delete(@Param("id") Long id);

    Entities.University findById(@Param("id") Long id);

    Entities.University findByName(@Param("name") String name);
}
