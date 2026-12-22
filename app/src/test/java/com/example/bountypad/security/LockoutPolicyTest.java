package com.example.bountypad.security;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LockoutPolicyTest {

    @Test
    public void noDelayForFirstAttempts() {
        for (int i = 0; i < 5; i++) assertEquals(0, LockoutPolicy.delayMs(i));
        // la 5e erreur (failures = 5) declenche le premier blocage
    }

    @Test
    public void delayDoublesThenCaps() {
        assertEquals(30000L, LockoutPolicy.delayMs(5));
        assertEquals(60000L, LockoutPolicy.delayMs(6));
        assertEquals(120000L, LockoutPolicy.delayMs(7));
        assertEquals(960000L, LockoutPolicy.delayMs(10));
        assertEquals(960000L, LockoutPolicy.delayMs(50));
    }
}
