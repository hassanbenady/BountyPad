package com.example.bountypad.model;

/** Controle la qualite d'un rapport avant soumission (score sur 100). */
public class QualityChecker {

    public static QualityResult evaluate(Finding f, ScopeChecker.Status scope) {
        QualityResult r = new QualityResult();
        int score = 0;

        if (safe(f.getTitle()).length() >= 10) score += 20;
        else r.getIssues().add("Titre trop court (10 caractères minimum).");

        if (safe(f.getImpact()).length() >= 20) score += 20;
        else r.getIssues().add("Impact non décrit : expliquez ce qu'un attaquant peut faire.");

        if (countNumberedSteps(safe(f.getSteps())) >= 2) score += 20;
        else r.getIssues().add("Étapes de reproduction : numérotez-les (1. 2. 3.), au moins 2 étapes.");

        if (!safe(f.getCvssVector()).isEmpty()) score += 20;
        else r.getIssues().add("CVSS non calculé : la gravité n'est pas justifiée.");

        if (scope == ScopeChecker.Status.INSIDE) score += 20;
        else if (scope == ScopeChecker.Status.OUTSIDE)
            r.getIssues().add("L'actif est HORS périmètre : le rapport sera rejeté.");
        else r.getIssues().add("Actif absent du périmètre enregistré : vérifiez-le manuellement.");

        r.setScore(score);
        return r;
    }

    /** Compte les lignes qui commencent par un numero suivi de '.' ou ')'. */
    static int countNumberedSteps(String steps) {
        int n = 0;
        for (String line : steps.split("\n")) {
            if (line.trim().matches("^\\d+[.)].*")) n++;
        }
        return n;
    }

    private static String safe(String s) { return s == null ? "" : s.trim(); }
}
