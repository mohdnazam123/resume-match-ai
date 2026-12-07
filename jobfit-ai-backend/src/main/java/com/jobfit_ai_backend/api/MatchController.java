package com.jobfit_ai_backend.api;

import com.jobfit_ai_backend.corejava.dto.ApiResponse;
import com.jobfit_ai_backend.service.MatchService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/match")
    public ApiResponse<MatchResponse> match(@RequestBody MatchRequest request) {
        return ApiResponse.ok(matchService.match(request));
    }
}