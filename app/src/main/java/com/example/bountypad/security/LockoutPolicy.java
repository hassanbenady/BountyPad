package com.example.bountypad.security;

/** Regle anti force brute : apres 5 echecs, delai d'attente qui double a chaque nouvel echec. */
public class LockoutPolicy {

    public static final int FREE_ATTEMPTS = 5;

    /** Delai (ms) a attendre apres le nombre d'echecs consecutifs donne : 0, puis 30 s, 60 s, 120 s... (max 16 min). */
    public static long delayMs(int failures) {
        if (failures < FREE_ATTEMPTS) return 0;
        int exp = Math.min(failures - FREE_ATTEMPTS, 5);
        return 30000L << exp;
    }
}
