package com.example.bountypad.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class NewFeaturesTest {

    private Finding f(int id, String title, String sev, String status, int bounty, String prog) {
        Finding x = new Finding();
        x.setId(id); x.setTitle(title); x.setSeverity(sev); x.setStatus(status);
        x.setBounty(bounty); x.setProgramName(prog); x.setAsset("a.example.com");
        return x;
    }

    private List<Finding> sample() {
        List<Finding> l = new ArrayList<>();
        l.add(f(1, "XSS profil", "Moyenne", "Soumis", 0, "Alpha"));
        l.add(f(2, "IDOR commandes", "Critique", "Payé", 500, "Beta"));
        l.add(f(3, "Fuite .git", "Faible", "Brouillon", 0, "Alpha"));
        return l;
    }

    @Test public void searchMatchesTitleAndProgram() {
        assertEquals(1, FindingFilter.apply(sample(), "idor", "", 0).size());
        assertEquals(2, FindingFilter.apply(sample(), "alpha", "", 0).size());
    }

    @Test public void statusFilter() {
        assertEquals(1, FindingFilter.apply(sample(), "", "Payé", 0).size());
    }

    @Test public void sortBySeverityAndBounty() {
        assertEquals(2, FindingFilter.apply(sample(), "", "", 1).get(0).getId());
        assertEquals(2, FindingFilter.apply(sample(), "", "", 2).get(0).getId());
        assertEquals(3, FindingFilter.apply(sample(), "", "", 0).get(0).getId());
    }

    @Test public void base64RoundTrip() {
        assertEquals("aGVsbG8=", Encoder.run(2, "hello"));
        assertEquals("hello", Encoder.run(3, "aGVsbG8="));
        assertEquals("Zm9vYg==", Encoder.run(2, "foob"));
    }

    @Test public void urlAndHex() {
        assertEquals("a%20b%26c", Encoder.run(0, "a b&c"));
        assertEquals("a b&c", Encoder.run(1, "a%20b%26c"));
        assertEquals("6869", Encoder.run(4, "hi"));
        assertEquals("hi", Encoder.run(5, "68 69"));
    }

    @Test public void hashesAndInvalidInput() {
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", Encoder.run(6, "hello"));
        assertEquals("5d41402abc4b2a76b9719d911017c592", Encoder.run(8, "hello"));
        assertTrue(Encoder.run(5, "xyz").startsWith("Entrée invalide"));
    }
}
