package com.example.bountypad.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/** Tests unitaires de la logique metier (aucun besoin d'emulateur). */
public class LogicTest {

    private ScopeItem item(String pattern, boolean in) {
        ScopeItem s = new ScopeItem();
        s.setPattern(pattern);
        s.setInScope(in);
        return s;
    }

    @Test
    public void cvss_referenceVectors() {
        assertEquals(9.8, CvssCalculator.score("N", "L", "N", "N", "U", "H", "H", "H"), 0.001);
        assertEquals(6.1, CvssCalculator.score("N", "L", "N", "R", "C", "L", "L", "N"), 0.001);
        assertEquals(10.0, CvssCalculator.score("N", "L", "N", "N", "C", "H", "H", "H"), 0.001);
        assertEquals(5.5, CvssCalculator.score("L", "L", "L", "N", "U", "H", "N", "N"), 0.001);
        assertEquals(0.0, CvssCalculator.score("N", "L", "N", "N", "U", "N", "N", "N"), 0.001);
    }

    @Test
    public void cvss_severityAndVector() {
        assertEquals("Critique", CvssCalculator.severity(9.8));
        assertEquals("Moyenne", CvssCalculator.severity(6.1));
        assertEquals("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
                CvssCalculator.vector("N", "L", "N", "N", "U", "H", "H", "H"));
    }

    @Test
    public void scope_rules() {
        List<ScopeItem> items = Arrays.asList(
                item("*.example.com", true), item("admin.example.com", false), item("api.test.io", true));
        assertEquals(ScopeChecker.Status.INSIDE, ScopeChecker.check("shop.example.com", items));
        assertEquals(ScopeChecker.Status.INSIDE, ScopeChecker.check("https://SHOP.example.com:8443/x?y=1", items));
        assertEquals(ScopeChecker.Status.OUTSIDE, ScopeChecker.check("admin.example.com", items));
        assertEquals(ScopeChecker.Status.UNKNOWN, ScopeChecker.check("example.com", items));
        assertEquals(ScopeChecker.Status.UNKNOWN, ScopeChecker.check("evilexample.com", items));
        assertEquals(ScopeChecker.Status.INSIDE, ScopeChecker.check("api.test.io", items));
    }

    @Test
    public void quality_score() {
        Finding f = new Finding();
        f.setTitle("Reflected XSS on search");
        f.setImpact("Attacker can steal session cookies of users");
        f.setSteps("1. Open /search\n2. Inject payload");
        f.setCvssVector("CVSS:3.1/AV:N/AC:L/PR:N/UI:R/S:C/C:L/I:L/A:N");
        assertEquals(100, QualityChecker.evaluate(f, ScopeChecker.Status.INSIDE).getScore());
        f.setSteps("just click");
        f.setCvssVector("");
        assertEquals(40, QualityChecker.evaluate(f, ScopeChecker.Status.OUTSIDE).getScore());
    }
}
