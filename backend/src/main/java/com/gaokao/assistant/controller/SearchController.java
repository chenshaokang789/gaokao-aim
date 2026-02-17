package com.gaokao.assistant.controller;

import com.gaokao.assistant.model.Entities;
import com.gaokao.assistant.mapper.SearchMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/search/majors")
public class SearchController {
    private final SearchMapper searchMapper;
    public SearchController(SearchMapper searchMapper) {
        this.searchMapper = searchMapper;
    }
    @GetMapping
    public ResponseEntity<List<Entities.SearchMajorResult>> search(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "subjectTrack", required = false) String subjectTrack,
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page
    ) {
        int limit = 20;
        int offset = (Math.max(page, 1) - 1) * limit;
        return ResponseEntity.ok(searchMapper.search(keyword, province, subjectTrack, limit, offset));
    }
}
