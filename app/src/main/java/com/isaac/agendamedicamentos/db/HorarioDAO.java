package com.isaac.agendamedicamentos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.isaac.agendamedicamentos.model.Horario;

import java.util.ArrayList;
import java.util.List;

public class HorarioDAO {
    private final BancoHelper helper;

    public HorarioDAO(Context context) {
        helper = new BancoHelper(context);
    }

    public long inserir(Horario horario) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BancoHelper.H_MEDICAMENTO_ID, horario.getMedicamentoId());
        values.put(BancoHelper.H_HORA, horario.getHora());
        values.put(BancoHelper.H_MINUTO, horario.getMinuto());
        values.put(BancoHelper.H_ATIVO, horario.getAtivo());
        long id = db.insert(BancoHelper.TABELA_HORARIOS, null, values);
        db.close();
        return id;
    }

    public void excluir(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(BancoHelper.TABELA_HORARIOS, BancoHelper.H_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Horario> listarPorMedicamento(long medicamentoId) {
        List<Horario> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(BancoHelper.TABELA_HORARIOS, null,
                BancoHelper.H_MEDICAMENTO_ID + "=?",
                new String[]{String.valueOf(medicamentoId)},
                null, null, BancoHelper.H_HORA + " ASC, " + BancoHelper.H_MINUTO + " ASC");
        while (cursor.moveToNext()) {
            Horario h = new Horario();
            h.setId(cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.H_ID)));
            h.setMedicamentoId(cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.H_MEDICAMENTO_ID)));
            h.setHora(cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.H_HORA)));
            h.setMinuto(cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.H_MINUTO)));
            h.setAtivo(cursor.getInt(cursor.getColumnIndexOrThrow(BancoHelper.H_ATIVO)));
            lista.add(h);
        }
        cursor.close();
        db.close();
        return lista;
    }
}
