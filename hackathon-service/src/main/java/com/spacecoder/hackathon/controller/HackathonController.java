package com.spacecoder.hackathon.controller;

import com.spacecoder.hackathon.dto.HackathonRequest;
import com.spacecoder.hackathon.dto.HackathonResponse;
import com.spacecoder.hackathon.dto.RegistrationRequest;
import com.spacecoder.hackathon.entity.HackathonStatus;
import com.spacecoder.hackathon.service.HackathonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/v1/hackathons")
public class HackathonController {

    @Autowired
    private HackathonService hackathonService;

    @GetMapping
    public ResponseEntity<List<HackathonResponse>> getAllHackathons(
            @RequestParam(required = false) HackathonStatus status) {
        List<HackathonResponse> list = hackathonService.getAllHackathons(status);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HackathonResponse> getHackathonById(@PathVariable Long id) {
        HackathonResponse response = hackathonService.getHackathonById(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<HackathonResponse> createHackathon(@Valid @RequestBody HackathonRequest request) {
        HackathonResponse created = hackathonService.createHackathon(request);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<Map<String, String>> registerParticipant(
            @PathVariable Long id,
            @Valid @RequestBody RegistrationRequest request) {
        String msg = hackathonService.registerParticipant(id, request);
        return ResponseEntity.ok(Map.of("message", msg));
    }
}
