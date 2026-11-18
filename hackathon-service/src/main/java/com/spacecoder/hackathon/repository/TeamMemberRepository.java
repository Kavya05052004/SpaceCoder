package com.spacecoder.hackathon.repository;

import com.spacecoder.hackathon.entity.Team;
import com.spacecoder.hackathon.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByTeam(Team team);
    boolean existsByTeamAndUserId(Team team, Long userId);
}
