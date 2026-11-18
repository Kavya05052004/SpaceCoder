package com.spacecoder.hackathon.service;

import com.spacecoder.hackathon.dto.JoinTeamRequest;
import com.spacecoder.hackathon.dto.TeamCreateRequest;
import com.spacecoder.hackathon.dto.TeamResponse;
import com.spacecoder.hackathon.entity.Hackathon;
import com.spacecoder.hackathon.entity.Team;
import com.spacecoder.hackathon.entity.TeamMember;
import com.spacecoder.hackathon.repository.HackathonRepository;
import com.spacecoder.hackathon.repository.TeamMemberRepository;
import com.spacecoder.hackathon.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private HackathonRepository hackathonRepository;

    @Transactional
    public TeamResponse createTeam(TeamCreateRequest request) {
        Hackathon h = hackathonRepository.findById(request.getHackathonId())
                .orElseThrow(() -> new IllegalArgumentException("Hackathon not found with id: " + request.getHackathonId()));

        if (!h.isTeamBased()) {
            throw new IllegalArgumentException("This hackathon does not support team-based participation.");
        }

        Team team = new Team();
        team.setHackathon(h);
        team.setName(request.getName());
        team.setTeamLeaderId(request.getTeamLeaderId());
        team.setInviteCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Team saved = teamRepository.save(team);

        TeamMember leaderMember = new TeamMember(saved, request.getTeamLeaderId());
        teamMemberRepository.save(leaderMember);

        return mapToResponse(saved);
    }

    @Transactional
    public TeamResponse joinTeam(JoinTeamRequest request) {
        Team team = teamRepository.findByInviteCode(request.getInviteCode())
                .orElseThrow(() -> new IllegalArgumentException("Invalid invite code: " + request.getInviteCode()));

        List<TeamMember> currentMembers = teamMemberRepository.findByTeam(team);
        if (currentMembers.size() >= team.getHackathon().getMaxTeamSize()) {
            throw new IllegalStateException("Team is already at maximum capacity (" + team.getHackathon().getMaxTeamSize() + ").");
        }

        if (teamMemberRepository.existsByTeamAndUserId(team, request.getUserId())) {
            throw new IllegalArgumentException("User is already a member of this team.");
        }

        TeamMember member = new TeamMember(team, request.getUserId());
        teamMemberRepository.save(member);

        return mapToResponse(team);
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long id) {
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Team not found with id: " + id));
        return mapToResponse(team);
    }

    private TeamResponse mapToResponse(Team team) {
        TeamResponse res = new TeamResponse();
        res.setId(team.getId());
        res.setHackathonId(team.getHackathon().getId());
        res.setName(team.getName());
        res.setTeamLeaderId(team.getTeamLeaderId());
        res.setInviteCode(team.getInviteCode());
        res.setCreatedAt(team.getCreatedAt());

        List<TeamMember> members = teamMemberRepository.findByTeam(team);
        res.setMemberUserIds(members.stream().map(TeamMember::getUserId).collect(Collectors.toList()));
        return res;
    }
}
