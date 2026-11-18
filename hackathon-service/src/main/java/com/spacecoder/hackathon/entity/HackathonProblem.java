package com.spacecoder.hackathon.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hackathon_problems")
public class HackathonProblem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hackathon_id", nullable = false)
    private Hackathon hackathon;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Column(nullable = false)
    private Integer points = 100;

    public HackathonProblem() {}

    public HackathonProblem(Hackathon hackathon, Long problemId, Integer points) {
        this.hackathon = hackathon;
        this.problemId = problemId;
        this.points = points;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Hackathon getHackathon() { return hackathon; }
    public void setHackathon(Hackathon hackathon) { this.hackathon = hackathon; }

    public Long getProblemId() { return problemId; }
    public void setProblemId(Long problemId) { this.problemId = problemId; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
}
