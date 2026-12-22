package com.example.bountypad.model;

/** Listes de valeurs partagees par les ecrans (types, gravites, statuts, plateformes). */
public class Catalog {

    public static final String[] VULN_TYPES = {"XSS", "IDOR", "Injection SQL", "SSRF", "CSRF",
            "Contournement d'authentification", "Divulgation d'informations",
            "Mauvaise configuration", "RCE", "Autre"};

    public static final String[] SEVERITIES = {"Aucune", "Faible", "Moyenne", "Élevée", "Critique"};

    public static final String STATUS_DRAFT = "Brouillon";
    public static final String STATUS_SUBMITTED = "Soumis";
    public static final String STATUS_TRIAGED = "Trié";
    public static final String STATUS_DUPLICATE = "Doublon";
    public static final String STATUS_NA = "Non applicable";
    public static final String STATUS_RESOLVED = "Résolu";
    public static final String STATUS_PAID = "Payé";

    public static final String[] STATUSES = {STATUS_DRAFT, STATUS_SUBMITTED, STATUS_TRIAGED,
            STATUS_DUPLICATE, STATUS_NA, STATUS_RESOLVED, STATUS_PAID};

    public static final String[] PLATFORMS = {"HackerOne", "Bugcrowd", "Intigriti", "YesWeHack",
            "Programme privé", "Autre"};

    public static final String[] SCOPE_TYPES = {"Domaine / joker", "API", "Application mobile", "Autre"};

    /** Couleur (ARGB) associee a une gravite. */
    public static int severityColor(String severity) {
        if (severity == null) return 0xFF757575;
        switch (severity) {
            case "Faible":    return 0xFF2E7D32;
            case "Moyenne":   return 0xFFF9A825;
            case "Élevée":    return 0xFFEF6C00;
            case "Critique":  return 0xFFC62828;
            default:          return 0xFF757575;
        }
    }

    /** Jours sans reponse apres lesquels un rapport "Soumis" est a relancer. */
    public static final int STALE_DAYS = 14;

    public static final String[] SORTS = {"Plus récents", "Gravité (haute d'abord)", "Gain (élevé d'abord)", "Titre (A-Z)"};

    /** Rang d'une gravite pour le tri (Critique = 4). */
    public static int severityRank(String severity) {
        for (int i = 0; i < SEVERITIES.length; i++) if (SEVERITIES[i].equals(severity)) return i;
        return 0;
    }

    /** Liste de methodologie proposee pour chaque nouveau programme. */
    public static final String[] CHECKLIST = {
            "Lire la politique du programme et le périmètre",
            "Énumérer les sous-domaines et technologies",
            "Cartographier les points d'entrée (formulaires, API, paramètres)",
            "Tester l'authentification et la réinitialisation du mot de passe",
            "Tester la gestion de session (cookies, expiration, déconnexion)",
            "Tester le contrôle d'accès (IDOR, élévation de privilèges)",
            "Tester les injections (XSS, SQL, commandes, templates)",
            "Tester la logique métier (paiement, codes promo, quotas)",
            "Vérifier les en-têtes de sécurité et la configuration CORS",
            "Chercher des fichiers ou secrets exposés (.git, .env, sauvegardes)",
            "Tester l'envoi de fichiers et les redirections ouvertes (SSRF)",
            "Vérifier que chaque découverte est dans le périmètre avant de rédiger"
    };
}
