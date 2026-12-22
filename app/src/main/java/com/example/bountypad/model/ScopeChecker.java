package com.example.bountypad.model;

import java.util.List;
import java.util.Locale;

/** Verifie si un actif est dans le perimetre d'un programme. */
public class ScopeChecker {

    public enum Status { INSIDE, OUTSIDE, UNKNOWN }

    /** Les interdictions sont prioritaires sur les autorisations. */
    public static Status check(String asset, List<ScopeItem> items) {
        String a = normalize(asset);
        if (a.isEmpty()) return Status.UNKNOWN;
        boolean inside = false;
        for (ScopeItem item : items) {
            if (matches(a, normalize(item.getPattern()))) {
                if (!item.isInScope()) return Status.OUTSIDE;
                inside = true;
            }
        }
        return inside ? Status.INSIDE : Status.UNKNOWN;
    }

    /** Un joker *.exemple.com couvre les sous-domaines mais pas exemple.com lui-meme. */
    static boolean matches(String asset, String pattern) {
        if (pattern.isEmpty()) return false;
        if (pattern.startsWith("*.")) {
            String suffix = pattern.substring(1);          // ".exemple.com"
            return asset.endsWith(suffix) && asset.length() > suffix.length();
        }
        return asset.equals(pattern);
    }

    /** Minuscules, sans schema (http://), sans chemin ni port. */
    static String normalize(String s) {
        if (s == null) return "";
        s = s.trim().toLowerCase(Locale.ROOT);
        int scheme = s.indexOf("://");
        if (scheme >= 0) s = s.substring(scheme + 3);
        int slash = s.indexOf('/');
        if (slash >= 0) s = s.substring(0, slash);
        int colon = s.indexOf(':');
        if (colon >= 0) s = s.substring(0, colon);
        return s;
    }
}
