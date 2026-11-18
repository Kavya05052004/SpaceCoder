package com.spacecoder.hackathon.repository;

import com.spacecoder.hackathon.entity.Hackathon;
import com.spacecoder.hackathon.entity.HackathonStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HackathonRepository extends JpaRepository<Hackathon, Long> {
    List<Hackathon> findByStatus(HackathonStatus status);
}
