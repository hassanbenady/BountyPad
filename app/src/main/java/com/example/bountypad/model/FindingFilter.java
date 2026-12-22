package com.example.bountypad.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Recherche, filtre par statut et tri d'une liste de rapports (logique pure, testable). */
public class FindingFilter {

    /** @param status null ou vide = tous ; @param sort index dans {@link Catalog#SORTS}. */
    public static List<Finding> apply(List<Finding> all, String query, String status, int sort) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Finding> out = new ArrayList<>();
        for (Finding f : all) {
            if (status != null && !status.isEmpty() && !status.equals(f.getStatus())) continue;
            if (!q.isEmpty() && !contains(f.getTitle(), q) && !contains(f.getAsset(), q)
                    && !contains(f.getVulnType(), q) && !contains(f.getProgramName(), q)) continue;
            out.add(f);
        }
        Comparator<Finding> cmp;
        switch (sort) {
            case 1:  cmp = (a, b) -> Integer.compare(Catalog.severityRank(b.getSeverity()),
                                                     Catalog.severityRank(a.getSeverity())); break;
            case 2:  cmp = (a, b) -> Integer.compare(b.getBounty(), a.getBounty()); break;
            case 3:  cmp = (a, b) -> safe(a.getTitle()).compareToIgnoreCase(safe(b.getTitle())); break;
            default: cmp = (a, b) -> Integer.compare(b.getId(), a.getId());
        }
        Collections.sort(out, cmp);
        return out;
    }

    private static boolean contains(String s, String q) { return s != null && s.toLowerCase(Locale.ROOT).contains(q); }
    private static String safe(String s) { return s == null ? "" : s; }
}
