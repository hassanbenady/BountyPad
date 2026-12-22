package com.example.bountypad.controller;

import android.content.Context;

import com.example.bountypad.data.DBHelper;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Finding;
import com.example.bountypad.model.QualityChecker;
import com.example.bountypad.model.QualityResult;
import com.example.bountypad.model.ScopeChecker;
import com.example.bountypad.model.ScopeItem;

import java.util.List;

/** Controleur : gere les rapports et appelle les verifications du modele. */
public class FindingController {

    private final DBHelper db;

    public FindingController(Context context) { this.db = new DBHelper(context.getApplicationContext()); }

    public List<Finding> getFindings(int programId) { return db.getFindings(programId); }
    public Finding getFinding(int id) { return db.getFinding(id); }
    public List<Finding> getAllFindings() { return db.getAllFindings(); }

    private static String now() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
    }

    /** Enregistre le rapport ; la date de statut change seulement si le statut change. */
    public void save(Finding f) {
        if (f.getId() > 0) {
            Finding old = db.getFinding(f.getId());
            boolean same = old != null && old.getStatus() != null && old.getStatus().equals(f.getStatus())
                    && old.getStatusAt() != null;
            f.setStatusAt(same ? old.getStatusAt() : now());
            db.updateFinding(f);
        } else {
            f.setStatusAt(now());
            db.addFinding(f);
        }
    }

    /** Cree une copie en brouillon (pratique pour la meme faille sur plusieurs actifs). */
    public long duplicate(Finding f) {
        Finding c = new Finding();
        c.setProgramId(f.getProgramId());
        c.setTitle(f.getTitle() + " (copie)");
        c.setAsset(f.getAsset());
        c.setVulnType(f.getVulnType());
        c.setCvssVector(f.getCvssVector());
        c.setCvssScore(f.getCvssScore());
        c.setSeverity(f.getSeverity());
        c.setSteps(f.getSteps());
        c.setImpact(f.getImpact());
        c.setStatus(Catalog.STATUS_DRAFT);
        c.setBounty(0);
        c.setCreatedAt(now());
        c.setStatusAt(c.getCreatedAt());
        return db.addFinding(c);
    }
    public void delete(int id) { db.deleteFinding(id); }

    public List<ScopeItem> getScope(int programId) { return db.getScopeItems(programId); }

    public ScopeChecker.Status scopeStatus(Finding f) {
        return ScopeChecker.check(f.getAsset(), db.getScopeItems(f.getProgramId()));
    }

    public QualityResult quality(Finding f) {
        return QualityChecker.evaluate(f, scopeStatus(f));
    }

    public String scopeLabel(ScopeChecker.Status s) {
        switch (s) {
            case INSIDE:  return "Dans le périmètre";
            case OUTSIDE: return "HORS périmètre";
            default:      return "Périmètre inconnu (à vérifier)";
        }
    }

    /** Texte du rapport pret a etre partage. */
    public String exportText(Finding f, String programName) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(f.getTitle()).append("\n\n");
        sb.append("Programme : ").append(programName).append("\n");
        sb.append("Actif : ").append(f.getAsset()).append("\n");
        sb.append("Type : ").append(f.getVulnType()).append("\n");
        sb.append("Gravité : ").append(f.getSeverity());
        if (f.getCvssVector() != null && !f.getCvssVector().isEmpty())
            sb.append(" (").append(f.getCvssScore()).append(" - ").append(f.getCvssVector()).append(")");
        sb.append("\nStatut : ").append(f.getStatus()).append("\n\n");
        sb.append("## Étapes de reproduction\n").append(f.getSteps()).append("\n\n");
        sb.append("## Impact\n").append(f.getImpact()).append("\n");
        return sb.toString();
    }
}
