package com.spacecoder.coding.repository;

import com.spacecoder.coding.entity.Submission;
import com.spacecoder.coding.entity.SubmissionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionResultRepository extends JpaRepository<SubmissionResult, Long> {
    List<SubmissionResult> findBySubmission(Submission submission);
}
