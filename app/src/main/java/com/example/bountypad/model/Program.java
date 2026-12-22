package com.example.bountypad.model;

public class Program {
    private int id;
    private String name;
    private String platform;
    private String url;
    private int payoutMin;
    private int payoutMax;
    private String notes;

    public Program() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public int getPayoutMin() { return payoutMin; }
    public void setPayoutMin(int payoutMin) { this.payoutMin = payoutMin; }
    public int getPayoutMax() { return payoutMax; }
    public void setPayoutMax(int payoutMax) { this.payoutMax = payoutMax; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
