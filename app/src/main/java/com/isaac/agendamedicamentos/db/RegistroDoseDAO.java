package com.isaac.agendamedicamentos.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.isaac.agendamedicamentos.model.RegistroDose;

import java.util.ArrayList;
import java.util.List;

public class RegistroDoseDAO {
    private final BancoHelper helper;

    public RegistroDoseDAO(Context context) {
        helper = new BancoHelper(context);
    }

    public long inserir(RegistroDose registro) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BancoHelper.R_MEDICAMENTO_ID, registro.getMedicamentoId());
        values.put(BancoHelper.R_NOME_MEDICAMENTO, registro.getNomeMedicamento());
        values.put(BancoHelper.R_DATA_HORA, registro.getDataHora());
        if (registro.getLatitude() != null) values.put(BancoHelper.R_LATITUDE, registro.getLatitude());
        if (registro.getLongitude() != null) values.put(BancoHelper.R_LONGITUDE, registro.getLongitude());
        long id = db.insert(BancoHelper.TABELA_REGISTROS, null, values);
        db.close();
        return id;
    }

    public List<RegistroDose> listarTodos() {
        List<RegistroDose> lista = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = db.query(BancoHelper.TABELA_REGISTROS, null, null, null, null, null, BancoHelper.R_ID + " DESC");
        while (cursor.moveToNext()) {
            RegistroDose r = new RegistroDose();
            r.setId(cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.R_ID)));
            r.setMedicamentoId(cursor.getLong(cursor.getColumnIndexOrThrow(BancoHelper.R_MEDICAMENTO_ID)));
            r.setNomeMedicamento(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.R_NOME_MEDICAMENTO)));
            r.setDataHora(cursor.getString(cursor.getColumnIndexOrThrow(BancoHelper.R_DATA_HORA)));
            int latIdx = cursor.getColumnIndexOrThrow(BancoHelper.R_LATITUDE);
            int lonIdx = cursor.getColumnIndexOrThrow(BancoHelper.R_LONGITUDE);
            if (!cursor.isNull(latIdx)) r.setLatitude(cursor.getDouble(latIdx));
            if (!cursor.isNull(lonIdx)) r.setLongitude(cursor.getDouble(lonIdx));
            lista.add(r);
        }
        cursor.close();
        db.close();
        return lista;
    }
}
