package com.spacecoder.hackathon.repository;

import com.spacecoder.hackathon.entity.Hackathon;
import com.spacecoder.hackathon.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByInviteCode(String inviteCode);
    List<Team> findByHackathon(Hackathon hackathon);
}
