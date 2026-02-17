package com.gaokao.assistant.controller;

import com.gaokao.assistant.dto.Models;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;

@RestController
@RequestMapping("/match")
public class MatchController {
    @PostMapping
    public ResponseEntity<Models.MatchResponse> match(@RequestBody Models.MatchRequest req) {
        Models.MatchResponse resp = new Models.MatchResponse();
        resp.chong = new ArrayList<>();
        resp.wen = new ArrayList<>();
        resp.bao = new ArrayList<>();
        return ResponseEntity.ok(resp);
    }
}
