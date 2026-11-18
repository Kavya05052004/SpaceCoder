package com.spacecoder.coding.repository;

import com.spacecoder.coding.entity.Problem;
import com.spacecoder.coding.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserId(Long userId);
    List<Submission> findByProblem(Problem problem);
    List<Submission> findByProblemAndUserId(Problem problem, Long userId);
}
