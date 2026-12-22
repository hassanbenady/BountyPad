package com.example.bountypad.model;

public class Finding {
    private int id;
    private int programId;
    private String asset;
    private String title;
    private String vulnType;
    private String cvssVector;
    private double cvssScore;
    private String severity;
    private String steps;
    private String impact;
    private String status;
    private int bounty;
    private String createdAt;
    private String statusAt;      // date du dernier changement de statut
    private String programName;   // renseigne seulement par les listes globales

    public Finding() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }
    public String getAsset() { return asset; }
    public void setAsset(String asset) { this.asset = asset; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getVulnType() { return vulnType; }
    public void setVulnType(String vulnType) { this.vulnType = vulnType; }
    public String getCvssVector() { return cvssVector; }
    public void setCvssVector(String cvssVector) { this.cvssVector = cvssVector; }
    public double getCvssScore() { return cvssScore; }
    public void setCvssScore(double cvssScore) { this.cvssScore = cvssScore; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }
    public String getImpact() { return impact; }
    public void setImpact(String impact) { this.impact = impact; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getBounty() { return bounty; }
    public void setBounty(int bounty) { this.bounty = bounty; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getStatusAt() { return statusAt; }
    public void setStatusAt(String statusAt) { this.statusAt = statusAt; }
    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }
}
