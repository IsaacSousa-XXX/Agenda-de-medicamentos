package com.isaac.agendamedicamentos.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoHelper extends SQLiteOpenHelper {

    public static final String NOME_BANCO = "agenda_medicamentos.db";
    public static final int VERSAO = 1;

    public static final String TABELA_MEDICAMENTOS = "medicamentos";
    public static final String COL_ID = "id";
    public static final String COL_NOME = "nome";
    public static final String COL_DOSE = "dose";
    public static final String COL_FORMA = "forma";
    public static final String COL_OBSERVACOES = "observacoes";
    public static final String COL_FOTO_PATH = "foto_path";
    public static final String COL_AUDIO_PATH = "audio_path";

    public BancoHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABELA_MEDICAMENTOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOME + " TEXT NOT NULL, " +
                COL_DOSE + " TEXT, " +
                COL_FORMA + " TEXT, " +
                COL_OBSERVACOES + " TEXT, " +
                COL_FOTO_PATH + " TEXT, " +
                COL_AUDIO_PATH + " TEXT" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_MEDICAMENTOS);
        onCreate(db);
    }
}
