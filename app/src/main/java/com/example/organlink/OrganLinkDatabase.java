
package com.example.organlink;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class OrganLinkDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OrganLink.db";
    private static final int DATABASE_VERSION = 3;

    public OrganLinkDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE Donors (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "age INTEGER NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                        "phone TEXT NOT NULL, " +
                        "city TEXT NOT NULL, " +
                        "organs TEXT NOT NULL, " +
                        "passwordHash TEXT NOT NULL, " +
                        "passwordSalt TEXT NOT NULL)"
        );

        db.execSQL(
                "CREATE TABLE Recipients (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "age INTEGER NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                        "phone TEXT NOT NULL, " +
                        "city TEXT NOT NULL, " +
                        "organNeeded TEXT NOT NULL, " +
                        "passwordHash TEXT NOT NULL, " +
                        "passwordSalt TEXT NOT NULL, " +
                        "hospital TEXT NOT NULL, " +
                        "doctor TEXT)"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE Donors ADD COLUMN passwordHash TEXT");
            db.execSQL("ALTER TABLE Donors ADD COLUMN passwordSalt TEXT");
            db.execSQL("ALTER TABLE Recipients ADD COLUMN passwordHash TEXT");
            db.execSQL("ALTER TABLE Recipients ADD COLUMN passwordSalt TEXT");
        }

        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE Recipients ADD COLUMN hospital TEXT");
            db.execSQL("ALTER TABLE Recipients ADD COLUMN doctor TEXT");
        }
    }
}
