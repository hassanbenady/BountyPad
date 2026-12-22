package com.example.bountypad.controller;

import android.content.Context;

import com.example.bountypad.data.DBHelper;
import com.example.bountypad.model.Stats;

/** Controleur du tableau de bord. */
public class DashboardController {

    private final DBHelper db;

    public DashboardController(Context context) { this.db = new DBHelper(context.getApplicationContext()); }

    public Stats getStats() { return db.getStats(); }
    public void clearAll() { db.clearAll(); }
}
