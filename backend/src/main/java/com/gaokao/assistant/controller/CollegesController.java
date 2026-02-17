package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.CollegeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/universities/{id}/colleges")
public class CollegesController {
    private final CollegeMapper collegeMapper;
    public CollegesController(CollegeMapper collegeMapper) {
        this.collegeMapper = collegeMapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.College>> list(@PathVariable("id") Long universityId) {
        return ResponseEntity.ok(collegeMapper.listByUniversity(universityId));
    }

    @GetMapping("/{collegeId}")
    public ResponseEntity<Entities.College> getById(@PathVariable("collegeId") Long collegeId) {
        Entities.College college = collegeMapper.findById(collegeId);
        if (college == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(college);
    }

    @GetMapping("/{collegeId}/majors")
    public ResponseEntity<List<Entities.CollegeMajor>> getMajors(@PathVariable("collegeId") Long collegeId) {
        return ResponseEntity.ok(collegeMapper.findMajorsByCollegeId(collegeId));
    }
}
