package com.example.bountypad.model;

/** Calcul du score de base CVSS 3.1 (metriques de base uniquement). */
public class CvssCalculator {

    private static double av(String v) {
        switch (v) { case "N": return 0.85; case "A": return 0.62; case "L": return 0.55; default: return 0.2; }
    }
    private static double ac(String v) { return v.equals("L") ? 0.77 : 0.44; }
    private static double pr(String v, boolean scopeChanged) {
        switch (v) {
            case "N": return 0.85;
            case "L": return scopeChanged ? 0.68 : 0.62;
            default:  return scopeChanged ? 0.5 : 0.27;
        }
    }
    private static double ui(String v) { return v.equals("N") ? 0.85 : 0.62; }
    private static double cia(String v) {
        switch (v) { case "H": return 0.56; case "L": return 0.22; default: return 0.0; }
    }

    /** Arrondi superieur a une decimale, tel que defini par la specification CVSS 3.1. */
    static double roundUp(double x) {
        long i = Math.round(x * 100000);
        if (i % 10000 == 0) return i / 100000.0;
        return (Math.floor(i / 10000.0) + 1) / 10.0;
    }

    public static double score(String av, String ac, String pr, String ui, String s,
                               String c, String i, String a) {
        boolean changed = s.equals("C");
        double iss = 1 - ((1 - cia(c)) * (1 - cia(i)) * (1 - cia(a)));
        double impact = changed ? 7.52 * (iss - 0.029) - 3.25 * Math.pow(iss - 0.02, 15) : 6.42 * iss;
        double expl = 8.22 * av(av) * ac(ac) * pr(pr, changed) * ui(ui);
        if (impact <= 0) return 0.0;
        double base = changed ? 1.08 * (impact + expl) : impact + expl;
        return roundUp(Math.min(base, 10));
    }

    public static String vector(String av, String ac, String pr, String ui, String s,
                                String c, String i, String a) {
        return "CVSS:3.1/AV:" + av + "/AC:" + ac + "/PR:" + pr + "/UI:" + ui
                + "/S:" + s + "/C:" + c + "/I:" + i + "/A:" + a;
    }

    public static String severity(double score) {
        if (score == 0.0) return "Aucune";
        if (score < 4.0) return "Faible";
        if (score < 7.0) return "Moyenne";
        if (score < 9.0) return "Élevée";
        return "Critique";
    }
}
