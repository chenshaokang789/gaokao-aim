package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.MajorMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/colleges/{id}/majors")
public class MajorsController {
    private final MajorMapper majorMapper;
    public MajorsController(MajorMapper majorMapper) {
        this.majorMapper = majorMapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.CollegeMajor>> list(@PathVariable("id") Long collegeId) {
        return ResponseEntity.ok(majorMapper.listByCollege(collegeId));
    }
}
