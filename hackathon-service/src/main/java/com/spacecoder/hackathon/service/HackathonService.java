package com.spacecoder.hackathon.service;

import com.spacecoder.hackathon.dto.*;
import com.spacecoder.hackathon.entity.*;
import com.spacecoder.hackathon.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HackathonService {

    @Autowired
    private HackathonRepository hackathonRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Transactional(readOnly = true)
    public List<HackathonResponse> getAllHackathons(HackathonStatus status) {
        List<Hackathon> list = (status != null)
                ? hackathonRepository.findByStatus(status)
                : hackathonRepository.findAll();
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HackathonResponse getHackathonById(Long id) {
        Hackathon h = hackathonRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hackathon not found with id: " + id));
        return mapToResponse(h);
    }

    @Transactional
    public HackathonResponse createHackathon(HackathonRequest request) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalArgumentException("End time cannot be before start time.");
        }
        if (request.getRegistrationDeadline().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("Registration deadline cannot be after start time.");
        }

        Hackathon h = new Hackathon();
        h.setTitle(request.getTitle());
        h.setDescription(request.getDescription());
        h.setBannerUrl(request.getBannerUrl());
        h.setStartTime(request.getStartTime());
        h.setEndTime(request.getEndTime());
        h.setRegistrationDeadline(request.getRegistrationDeadline());
        h.setStatus(request.getStatus() != null ? request.getStatus() : HackathonStatus.UPCOMING);
        h.setTeamBased(request.isTeamBased());
        h.setMaxTeamSize(request.getMaxTeamSize());
        h.setCreatedBy(request.getCreatedBy() != null ? request.getCreatedBy() : 1L);

        Hackathon saved = hackathonRepository.save(h);
        return mapToResponse(saved);
    }

    @Transactional
    public String registerParticipant(Long hackathonId, RegistrationRequest request) {
        Hackathon h = hackathonRepository.findById(hackathonId)
                .orElseThrow(() -> new IllegalArgumentException("Hackathon not found with id: " + hackathonId));

        if (LocalDateTime.now().isAfter(h.getRegistrationDeadline())) {
            throw new IllegalStateException("Registration deadline has passed.");
        }

        if (registrationRepository.existsByHackathonAndUserId(h, request.getUserId())) {
            throw new IllegalArgumentException("User is already registered for this hackathon.");
        }

        Registration reg = new Registration(h, request.getUserId(), request.getTeamId());
        registrationRepository.save(reg);

        return "Successfully registered for hackathon: " + h.getTitle();
    }

    private HackathonResponse mapToResponse(Hackathon h) {
        HackathonResponse res = new HackathonResponse();
        res.setId(h.getId());
        res.setTitle(h.getTitle());
        res.setDescription(h.getDescription());
        res.setBannerUrl(h.getBannerUrl());
        res.setStartTime(h.getStartTime());
        res.setEndTime(h.getEndTime());
        res.setRegistrationDeadline(h.getRegistrationDeadline());
        res.setStatus(h.getStatus());
        res.setTeamBased(h.isTeamBased());
        res.setMaxTeamSize(h.getMaxTeamSize());
        res.setCreatedBy(h.getCreatedBy());
        res.setCreatedAt(h.getCreatedAt());
        return res;
    }
}
