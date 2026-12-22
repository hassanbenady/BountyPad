package com.example.bountypad.controller;

import android.content.Context;

import com.example.bountypad.data.DBHelper;
import com.example.bountypad.model.Catalog;

import java.util.List;

/** Controleur de la liste de methodologie d'un programme. */
public class ChecklistController {

    private final DBHelper db;

    public ChecklistController(Context context) { this.db = new DBHelper(context.getApplicationContext()); }

    /** Au premier acces, remplit la liste avec la methodologie standard. */
    public List<DBHelper.CheckItem> items(int programId) {
        List<DBHelper.CheckItem> items = db.getChecklist(programId);
        if (items.isEmpty()) {
            for (String label : Catalog.CHECKLIST) db.addChecklistItem(programId, label);
            items = db.getChecklist(programId);
        }
        return items;
    }

    public void add(int programId, String label) { db.addChecklistItem(programId, label); }
    public void setDone(int id, boolean done) { db.setChecklistDone(id, done); }
    public void delete(int id) { db.deleteChecklistItem(id); }
}
