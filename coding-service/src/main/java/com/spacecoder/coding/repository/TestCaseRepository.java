package com.spacecoder.coding.repository;

import com.spacecoder.coding.entity.Problem;
import com.spacecoder.coding.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblemAndIsSample(Problem problem, boolean isSample);
    List<TestCase> findByProblem(Problem problem);
}
