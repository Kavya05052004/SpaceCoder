package com.spacecoder.coding.repository;

import com.spacecoder.coding.entity.Difficulty;
import com.spacecoder.coding.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {
    Optional<Problem> findBySlug(String slug);
    List<Problem> findByDifficulty(Difficulty difficulty);
    Boolean existsBySlug(String slug);
}
