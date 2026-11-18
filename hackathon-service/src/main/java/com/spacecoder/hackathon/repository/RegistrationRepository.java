package com.spacecoder.hackathon.repository;

import com.spacecoder.hackathon.entity.Hackathon;
import com.spacecoder.hackathon.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByHackathon(Hackathon hackathon);
    Optional<Registration> findByHackathonAndUserId(Hackathon hackathon, Long userId);
    boolean existsByHackathonAndUserId(Hackathon hackathon, Long userId);
}
