package com.spacecoder.hackathon.repository;

import com.spacecoder.hackathon.entity.Hackathon;
import com.spacecoder.hackathon.entity.HackathonProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HackathonProblemRepository extends JpaRepository<HackathonProblem, Long> {
    List<HackathonProblem> findByHackathon(Hackathon hackathon);
}
