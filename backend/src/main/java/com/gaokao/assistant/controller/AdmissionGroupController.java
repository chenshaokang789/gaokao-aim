package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.AdmissionGroupMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/admission-groups")
public class AdmissionGroupController {
    private final AdmissionGroupMapper mapper;
    public AdmissionGroupController(AdmissionGroupMapper mapper) {
        this.mapper = mapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.AdmissionGroup>> list(
            @RequestParam(value = "universityId", required = false) Long universityId,
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "year", required = false) Integer year
    ) {
        return ResponseEntity.ok(mapper.list(universityId, province, year));
    }
}
