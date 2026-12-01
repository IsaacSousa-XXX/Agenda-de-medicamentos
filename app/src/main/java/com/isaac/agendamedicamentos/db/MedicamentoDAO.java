package com.isaac.agendamedicamentos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.isaac.agendamedicamentos.model.Medicamento;

import java.util.ArrayList;
import java.util.List;

public class MedicamentoDAO {

    private final BancoHelper helper;

    public MedicamentoDAO(Context context) {
        helper = new BancoHelper(context);
    }

    public long inserir(Medicamento medicamento) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = preencherValores(medicamento);
        long id = db.insert(BancoHelper.TABELA_MEDICAMENTOS, null, values);
        db.close();
        return id;
    }

    public int atualizar(Medicamento medicamento) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = preencherValores(medicamento);
        String[] args = {String.valueOf(medicamento.getId())};
        int linhas = db.update(BancoHelper.TABELA_MEDICAMENTOS, values, BancoHelper.COL_ID + "=?", args);
        db.close();
        return linhas;
    }

    public int excluir(Long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String[] args = {String.valueOf(id)};
        int linhas = db.delete(BancoHelper.TABELA_MEDICAMENTOS, BancoHelper.COL_ID + "=?", args);
        db.close();
        return linhas;
    }

    public List<Medicamento> listarTodos() {
        List<Medicamento> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(BancoHelper.TABELA_MEDICAMENTOS, null, null, null, null, null, BancoHelper.COL_NOME + " ASC");

        while (cursor.moveToNext()) {
            Medicamento m = new Medicamento();
            m.setId(cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.COL_ID)));
            m.setNome(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_NOME)));
            m.setDose(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_DOSE)));
            m.setForma(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_FORMA)));
            m.setObservacoes(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_OBSERVACOES)));
            m.setFotoPath(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_FOTO_PATH)));
            m.setAudioPath(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.COL_AUDIO_PATH)));
            lista.add(m);
        }
        cursor.close();
        db.close();
        return lista;
    }

    private ContentValues preencherValores(Medicamento medicamento) {
        ContentValues values = new ContentValues();
        values.put(BancoHelper.COL_NOME, medicamento.getNome());
        values.put(BancoHelper.COL_DOSE, medicamento.getDose());
        values.put(BancoHelper.COL_FORMA, medicamento.getForma());
        values.put(BancoHelper.COL_OBSERVACOES, medicamento.getObservacoes());
        values.put(BancoHelper.COL_FOTO_PATH, medicamento.getFotoPath());
        values.put(BancoHelper.COL_AUDIO_PATH, medicamento.getAudioPath());
        return values;
    }
}
