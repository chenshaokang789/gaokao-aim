package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.CutoffMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/cutoffs")
public class CutoffController {
    private final CutoffMapper cutoffMapper;
    public CutoffController(CutoffMapper cutoffMapper) {
        this.cutoffMapper = cutoffMapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.Cutoff>> list(
            @RequestParam(value = "universityId", required = false) Long universityId,
            @RequestParam(value = "collegeId", required = false) Long collegeId,
            @RequestParam(value = "majorId", required = false) Long majorId,
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "subjectTrack", required = false) String subjectTrack
    ) {
        return ResponseEntity.ok(cutoffMapper.list(universityId, collegeId, majorId, province, year, subjectTrack));
    }
}
