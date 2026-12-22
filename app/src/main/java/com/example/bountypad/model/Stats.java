package com.example.bountypad.model;

import java.util.HashMap;
import java.util.Map;

/** Statistiques du tableau de bord. */
public class Stats {

    private int programs;
    private int bountyTotal;
    private int staleCount;
    private String topProgram = "";
    private int topProgramBounty;
    private final Map<String, Integer> byStatus = new HashMap<>();

    public int getPrograms() { return programs; }
    public void setPrograms(int programs) { this.programs = programs; }
    public int getBountyTotal() { return bountyTotal; }
    public void setBountyTotal(int bountyTotal) { this.bountyTotal = bountyTotal; }

    public int getStaleCount() { return staleCount; }
    public void setStaleCount(int n) { this.staleCount = n; }
    public String getTopProgram() { return topProgram; }
    public int getTopProgramBounty() { return topProgramBounty; }
    public void setTopProgram(String name, int bounty) { this.topProgram = name; this.topProgramBounty = bounty; }

    public void setCount(String status, int count) { byStatus.put(status, count); }

    public int count(String status) {
        Integer n = byStatus.get(status);
        return n == null ? 0 : n;
    }

    public int totalFindings() {
        int n = 0;
        for (int v : byStatus.values()) n += v;
        return n;
    }

    /** Rapports qui ont ete envoyes a la plateforme (tout sauf les brouillons). */
    public int submitted() { return totalFindings() - count(Catalog.STATUS_DRAFT); }

    /** Rapports reconnus valides par la plateforme. */
    public int accepted() {
        return count(Catalog.STATUS_TRIAGED) + count(Catalog.STATUS_RESOLVED) + count(Catalog.STATUS_PAID);
    }

    /** Taux d'acceptation en pourcentage (0 si rien n'a ete soumis). */
    public int acceptanceRate() {
        int s = submitted();
        return s == 0 ? 0 : Math.round(100f * accepted() / s);
    }
}
