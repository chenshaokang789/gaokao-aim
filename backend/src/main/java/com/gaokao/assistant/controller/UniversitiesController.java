package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.UniversityMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/universities")
public class UniversitiesController {
    private final UniversityMapper universityMapper;
    public UniversitiesController(UniversityMapper universityMapper) {
        this.universityMapper = universityMapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.University>> list(
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "keyword", required = false) String keyword
    ) {
        return ResponseEntity.ok(universityMapper.list(province, type, keyword));
    }
}
