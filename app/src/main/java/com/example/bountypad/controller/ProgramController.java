package com.example.bountypad.controller;

import android.content.Context;

import com.example.bountypad.data.DBHelper;
import com.example.bountypad.model.Program;
import com.example.bountypad.model.ScopeItem;

import java.util.List;

/** Controleur : relie les vues "programmes" et "perimetre" au modele et a la base. */
public class ProgramController {

    private final DBHelper db;

    public ProgramController(Context context) { this.db = new DBHelper(context.getApplicationContext()); }

    public List<Program> getPrograms() { return db.getPrograms(); }
    public Program getProgram(int id) { return db.getProgram(id); }
    public int countFindings(int programId) { return db.countFindings(programId); }
    public void save(Program p) { if (p.getId() > 0) db.updateProgram(p); else db.addProgram(p); }
    public void delete(int id) { db.deleteProgram(id); }

    public List<ScopeItem> getScope(int programId) { return db.getScopeItems(programId); }
    public void addScopeItem(ScopeItem s) { db.addScopeItem(s); }
    public void deleteScopeItem(int id) { db.deleteScopeItem(id); }
}
