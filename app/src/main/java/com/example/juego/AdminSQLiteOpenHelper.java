package com.example.juego;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AdminSQLiteOpenHelper extends SQLiteOpenHelper {

    public AdminSQLiteOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creamos la tabla para guardar la racha de victorias
        db.execSQL("create table puntaje(id int primary key, racha int)");
        // Insertamos el registro inicial
        db.execSQL("insert into puntaje values(1, 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Si la versión cambia, podrías borrar y recrear, pero para este juego lo dejamos así
    }
}