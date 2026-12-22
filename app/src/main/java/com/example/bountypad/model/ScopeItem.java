package com.example.bountypad.model;

public class ScopeItem {
    private int id;
    private int programId;
    private String pattern;
    private String type;
    private boolean inScope;

    public ScopeItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProgramId() { return programId; }
    public void setProgramId(int programId) { this.programId = programId; }
    public String getPattern() { return pattern; }
    public void setPattern(String pattern) { this.pattern = pattern; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isInScope() { return inScope; }
    public void setInScope(boolean inScope) { this.inScope = inScope; }
}
