package com.isaac.agendamedicamentos.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoHelper extends SQLiteOpenHelper {

    public static final String NOME_BANCO = "agenda_medicamentos.db";
    public static final int VERSAO = 3;

    public static final String TABELA_MEDICAMENTOS = "medicamentos";
    public static final String COL_ID = "id";
    public static final String COL_NOME = "nome";
    public static final String COL_DOSE = "dose";
    public static final String COL_FORMA = "forma";
    public static final String COL_OBSERVACOES = "observacoes";
    public static final String COL_FOTO_PATH = "foto_path";
    public static final String COL_AUDIO_PATH = "audio_path";

    public static final String TABELA_HORARIOS = "horarios";
    public static final String H_ID = "id";
    public static final String H_MEDICAMENTO_ID = "medicamento_id";
    public static final String H_HORA = "hora";
    public static final String H_MINUTO = "minuto";
    public static final String H_ATIVO = "ativo";

    public static final String TABELA_REGISTROS = "registros_dose";
    public static final String R_ID = "id";
    public static final String R_MEDICAMENTO_ID = "medicamento_id";
    public static final String R_NOME_MEDICAMENTO = "nome_medicamento";
    public static final String R_DATA_HORA = "data_hora";
    public static final String R_LATITUDE = "latitude";
    public static final String R_LONGITUDE = "longitude";

    public BancoHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        criarTabelaMedicamentos(db);
        criarTabelaHorarios(db);
        criarTabelaRegistros(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            criarTabelaHorarios(db);
        }
        if (oldVersion < 3) {
            criarTabelaRegistros(db);
        }
    }

    private void criarTabelaMedicamentos(SQLiteDatabase db) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABELA_MEDICAMENTOS + " (" +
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

    private void criarTabelaHorarios(SQLiteDatabase db) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABELA_HORARIOS + " (" +
                H_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                H_MEDICAMENTO_ID + " INTEGER NOT NULL, " +
                H_HORA + " INTEGER NOT NULL, " +
                H_MINUTO + " INTEGER NOT NULL, " +
                H_ATIVO + " INTEGER NOT NULL DEFAULT 1" +
                ")";
        db.execSQL(sql);
    }

    private void criarTabelaRegistros(SQLiteDatabase db) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABELA_REGISTROS + " (" +
                R_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                R_MEDICAMENTO_ID + " INTEGER, " +
                R_NOME_MEDICAMENTO + " TEXT, " +
                R_DATA_HORA + " TEXT, " +
                R_LATITUDE + " REAL, " +
                R_LONGITUDE + " REAL" +
                ")";
        db.execSQL(sql);
    }
}
