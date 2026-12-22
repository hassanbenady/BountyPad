package com.example.bountypad.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExtraLogicTest {

    @Test
    public void stats_acceptanceRate() {
        Stats s = new Stats();
        s.setCount(Catalog.STATUS_DRAFT, 2);
        s.setCount(Catalog.STATUS_SUBMITTED, 1);
        s.setCount(Catalog.STATUS_TRIAGED, 1);
        s.setCount(Catalog.STATUS_DUPLICATE, 1);
        s.setCount(Catalog.STATUS_PAID, 1);
        assertEquals(6, s.totalFindings());
        assertEquals(4, s.submitted());      // les brouillons ne comptent pas
        assertEquals(2, s.accepted());       // trie + paye
        assertEquals(50, s.acceptanceRate());
    }

    @Test
    public void stats_emptyIsZero() {
        Stats s = new Stats();
        assertEquals(0, s.acceptanceRate());
        assertEquals(0, s.count("inconnu"));
    }

    @Test
    public void templates_existForEveryType() {
        for (String type : Catalog.VULN_TYPES) {
            assertTrue(type, ReportTemplates.steps(type).contains("1."));
            assertTrue(type, ReportTemplates.impact(type).length() > 20);
        }
    }

    @Test
    public void templates_passTheNumberedStepsCheck() {
        for (String type : Catalog.VULN_TYPES) {
            assertTrue(type, QualityChecker.countNumberedSteps(ReportTemplates.steps(type)) >= 2);
        }
    }
}
