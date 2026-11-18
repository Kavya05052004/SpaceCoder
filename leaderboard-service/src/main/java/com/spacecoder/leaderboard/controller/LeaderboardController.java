package com.spacecoder.leaderboard.controller;

import com.spacecoder.leaderboard.dto.LeaderboardResponse;
import com.spacecoder.leaderboard.dto.ScoreSubmissionDto;
import com.spacecoder.leaderboard.service.LeaderboardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/leaderboards")
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    @GetMapping("/{hackathonId}")
    public ResponseEntity<LeaderboardResponse> getLeaderboard(@PathVariable Long hackathonId) {
        LeaderboardResponse response = leaderboardService.getLeaderboard(hackathonId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/score")
    public ResponseEntity<Map<String, String>> recordScore(@Valid @RequestBody ScoreSubmissionDto dto) {
        leaderboardService.recordScore(dto);
        return ResponseEntity.ok(Map.of("message", "Score recorded and leaderboard updated successfully."));
    }

    @PostMapping("/{hackathonId}/finalize")
    public ResponseEntity<LeaderboardResponse> finalizeLeaderboard(@PathVariable Long hackathonId) {
        LeaderboardResponse response = leaderboardService.finalizeLeaderboard(hackathonId);
        return ResponseEntity.ok(response);
    }
}
