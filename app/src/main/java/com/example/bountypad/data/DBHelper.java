package com.example.bountypad.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.bountypad.model.Finding;
import com.example.bountypad.model.Program;
import com.example.bountypad.model.ScopeItem;
import com.example.bountypad.model.Stats;

import java.util.ArrayList;
import java.util.List;

/** Acces a la base SQLite : creation des tables et operations CRUD. */
public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "bountypad.db";
    private static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);   // active ON DELETE CASCADE
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE program (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, "
                + "platform TEXT, url TEXT, payout_min INTEGER, payout_max INTEGER, notes TEXT)");
        db.execSQL("CREATE TABLE scope_item (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "program_id INTEGER NOT NULL REFERENCES program(id) ON DELETE CASCADE, "
                + "pattern TEXT NOT NULL, type TEXT, in_scope INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE finding (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "program_id INTEGER NOT NULL REFERENCES program(id) ON DELETE CASCADE, "
                + "asset TEXT, title TEXT NOT NULL, vuln_type TEXT, cvss_vector TEXT, cvss_score REAL, "
                + "severity TEXT, steps TEXT, impact TEXT, status TEXT, bounty INTEGER, created_at TEXT, status_at TEXT)");
        createChecklist(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // migration sans perte de donnees
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE finding ADD COLUMN status_at TEXT");
            db.execSQL("UPDATE finding SET status_at = created_at");
            createChecklist(db);
        }
    }

    private void createChecklist(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE checklist_item (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "program_id INTEGER NOT NULL REFERENCES program(id) ON DELETE CASCADE, "
                + "label TEXT NOT NULL, done INTEGER NOT NULL DEFAULT 0)");
    }

    // ---------------------------------------------------------------- Programmes

    private ContentValues toValues(Program p) {
        ContentValues v = new ContentValues();
        v.put("name", p.getName());
        v.put("platform", p.getPlatform());
        v.put("url", p.getUrl());
        v.put("payout_min", p.getPayoutMin());
        v.put("payout_max", p.getPayoutMax());
        v.put("notes", p.getNotes());
        return v;
    }

    private Program readProgram(Cursor c) {
        Program p = new Program();
        p.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        p.setName(c.getString(c.getColumnIndexOrThrow("name")));
        p.setPlatform(c.getString(c.getColumnIndexOrThrow("platform")));
        p.setUrl(c.getString(c.getColumnIndexOrThrow("url")));
        p.setPayoutMin(c.getInt(c.getColumnIndexOrThrow("payout_min")));
        p.setPayoutMax(c.getInt(c.getColumnIndexOrThrow("payout_max")));
        p.setNotes(c.getString(c.getColumnIndexOrThrow("notes")));
        return p;
    }

    public long addProgram(Program p) { return getWritableDatabase().insert("program", null, toValues(p)); }

    public void updateProgram(Program p) {
        getWritableDatabase().update("program", toValues(p), "id=?", new String[]{String.valueOf(p.getId())});
    }

    public void deleteProgram(int id) {
        getWritableDatabase().delete("program", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Program> getPrograms() {
        List<Program> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("program", null, null, null, null, null, "name COLLATE NOCASE")) {
            while (c.moveToNext()) list.add(readProgram(c));
        }
        return list;
    }

    public Program getProgram(int id) {
        try (Cursor c = getReadableDatabase().query("program", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? readProgram(c) : null;
        }
    }

    public int countFindings(int programId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM finding WHERE program_id=?", new String[]{String.valueOf(programId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ----------------------------------------------------------------- Perimetre

    public long addScopeItem(ScopeItem s) {
        ContentValues v = new ContentValues();
        v.put("program_id", s.getProgramId());
        v.put("pattern", s.getPattern());
        v.put("type", s.getType());
        v.put("in_scope", s.isInScope() ? 1 : 0);
        return getWritableDatabase().insert("scope_item", null, v);
    }

    public void deleteScopeItem(int id) {
        getWritableDatabase().delete("scope_item", "id=?", new String[]{String.valueOf(id)});
    }

    public List<ScopeItem> getScopeItems(int programId) {
        List<ScopeItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("scope_item", null, "program_id=?",
                new String[]{String.valueOf(programId)}, null, null, "in_scope DESC, pattern")) {
            while (c.moveToNext()) {
                ScopeItem s = new ScopeItem();
                s.setId(c.getInt(c.getColumnIndexOrThrow("id")));
                s.setProgramId(c.getInt(c.getColumnIndexOrThrow("program_id")));
                s.setPattern(c.getString(c.getColumnIndexOrThrow("pattern")));
                s.setType(c.getString(c.getColumnIndexOrThrow("type")));
                s.setInScope(c.getInt(c.getColumnIndexOrThrow("in_scope")) == 1);
                list.add(s);
            }
        }
        return list;
    }

    // ------------------------------------------------------------------ Rapports

    private ContentValues toValues(Finding f) {
        ContentValues v = new ContentValues();
        v.put("program_id", f.getProgramId());
        v.put("asset", f.getAsset());
        v.put("title", f.getTitle());
        v.put("vuln_type", f.getVulnType());
        v.put("cvss_vector", f.getCvssVector());
        v.put("cvss_score", f.getCvssScore());
        v.put("severity", f.getSeverity());
        v.put("steps", f.getSteps());
        v.put("impact", f.getImpact());
        v.put("status", f.getStatus());
        v.put("bounty", f.getBounty());
        v.put("created_at", f.getCreatedAt());
        v.put("status_at", f.getStatusAt());
        return v;
    }

    private Finding readFinding(Cursor c) {
        Finding f = new Finding();
        f.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        f.setProgramId(c.getInt(c.getColumnIndexOrThrow("program_id")));
        f.setAsset(c.getString(c.getColumnIndexOrThrow("asset")));
        f.setTitle(c.getString(c.getColumnIndexOrThrow("title")));
        f.setVulnType(c.getString(c.getColumnIndexOrThrow("vuln_type")));
        f.setCvssVector(c.getString(c.getColumnIndexOrThrow("cvss_vector")));
        f.setCvssScore(c.getDouble(c.getColumnIndexOrThrow("cvss_score")));
        f.setSeverity(c.getString(c.getColumnIndexOrThrow("severity")));
        f.setSteps(c.getString(c.getColumnIndexOrThrow("steps")));
        f.setImpact(c.getString(c.getColumnIndexOrThrow("impact")));
        f.setStatus(c.getString(c.getColumnIndexOrThrow("status")));
        f.setBounty(c.getInt(c.getColumnIndexOrThrow("bounty")));
        f.setCreatedAt(c.getString(c.getColumnIndexOrThrow("created_at")));
        f.setStatusAt(c.getString(c.getColumnIndexOrThrow("status_at")));
        int pn = c.getColumnIndex("program_name");
        if (pn >= 0) f.setProgramName(c.getString(pn));
        return f;
    }

    public long addFinding(Finding f) { return getWritableDatabase().insert("finding", null, toValues(f)); }

    public void updateFinding(Finding f) {
        getWritableDatabase().update("finding", toValues(f), "id=?", new String[]{String.valueOf(f.getId())});
    }

    public void deleteFinding(int id) {
        getWritableDatabase().delete("finding", "id=?", new String[]{String.valueOf(id)});
    }

    public List<Finding> getFindings(int programId) {
        List<Finding> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("finding", null, "program_id=?",
                new String[]{String.valueOf(programId)}, null, null, "id DESC")) {
            while (c.moveToNext()) list.add(readFinding(c));
        }
        return list;
    }

    /** Tous les rapports de tous les programmes (avec le nom du programme). */
    public List<Finding> getAllFindings() {
        List<Finding> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT finding.*, program.name AS program_name FROM finding "
                        + "JOIN program ON program.id = finding.program_id ORDER BY finding.id DESC", null)) {
            while (c.moveToNext()) list.add(readFinding(c));
        }
        return list;
    }

    public Finding getFinding(int id) {
        try (Cursor c = getReadableDatabase().query("finding", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? readFinding(c) : null;
        }
    }

    // ------------------------------------------------------------ Statistiques

    public Stats getStats() {
        Stats st = new Stats();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM program", null)) {
            if (c.moveToFirst()) st.setPrograms(c.getInt(0));
        }
        try (Cursor c = db.rawQuery("SELECT status, COUNT(*) FROM finding GROUP BY status", null)) {
            while (c.moveToNext()) st.setCount(c.getString(0), c.getInt(1));
        }
        try (Cursor c = db.rawQuery("SELECT COALESCE(SUM(bounty), 0) FROM finding", null)) {
            if (c.moveToFirst()) st.setBountyTotal(c.getInt(0));
        }
        // rapports "Soumis" sans nouvelle depuis plus de STALE_DAYS jours
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM finding WHERE status=? AND status_at < "
                + "strftime('%Y-%m-%d %H:%M', 'now', 'localtime', '-" + com.example.bountypad.model.Catalog.STALE_DAYS
                + " days')", new String[]{com.example.bountypad.model.Catalog.STATUS_SUBMITTED})) {
            if (c.moveToFirst()) st.setStaleCount(c.getInt(0));
        }
        try (Cursor c = db.rawQuery("SELECT program.name, SUM(finding.bounty) AS total FROM finding "
                + "JOIN program ON program.id = finding.program_id GROUP BY program.id "
                + "HAVING total > 0 ORDER BY total DESC LIMIT 1", null)) {
            if (c.moveToFirst()) st.setTopProgram(c.getString(0), c.getInt(1));
        }
        return st;
    }

    // ------------------------------------------------------------- Checklist

    public static class CheckItem {
        public int id; public String label; public boolean done;
    }

    public List<CheckItem> getChecklist(int programId) {
        List<CheckItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query("checklist_item", null, "program_id=?",
                new String[]{String.valueOf(programId)}, null, null, "id")) {
            while (c.moveToNext()) {
                CheckItem it = new CheckItem();
                it.id = c.getInt(c.getColumnIndexOrThrow("id"));
                it.label = c.getString(c.getColumnIndexOrThrow("label"));
                it.done = c.getInt(c.getColumnIndexOrThrow("done")) == 1;
                list.add(it);
            }
        }
        return list;
    }

    public void addChecklistItem(int programId, String label) {
        ContentValues v = new ContentValues();
        v.put("program_id", programId);
        v.put("label", label);
        v.put("done", 0);
        getWritableDatabase().insert("checklist_item", null, v);
    }

    public void setChecklistDone(int id, boolean done) {
        ContentValues v = new ContentValues();
        v.put("done", done ? 1 : 0);
        getWritableDatabase().update("checklist_item", v, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteChecklistItem(int id) {
        getWritableDatabase().delete("checklist_item", "id=?", new String[]{String.valueOf(id)});
    }

    /** Efface toutes les donnees (programmes, perimetre et rapports). */
    public void clearAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("finding", null, null);
        db.delete("scope_item", null, null);
        db.delete("program", null, null);
    }
}
