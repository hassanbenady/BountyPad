package com.example.bountypad.model;

import java.util.ArrayList;
import java.util.List;

public class QualityResult {
    private int score;
    private final List<String> issues = new ArrayList<>();

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public List<String> getIssues() { return issues; }
}
