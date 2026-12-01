package com.isaac.agendamedicamentos.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.isaac.agendamedicamentos.R;
import com.isaac.agendamedicamentos.model.RegistroDose;

import java.util.List;

public class HistoricoAdapter extends ArrayAdapter<RegistroDose> {

    public HistoricoAdapter(@NonNull Context context, @NonNull List<RegistroDose> objetos) {
        super(context, 0, objetos);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_historico, parent, false);
        }
        RegistroDose r = getItem(position);
        TextView titulo = convertView.findViewById(R.id.txtHistoricoTitulo);
        TextView detalhe = convertView.findViewById(R.id.txtHistoricoDetalhe);
        if (r != null) {
            titulo.setText(r.getNomeMedicamento());
            String d = r.getDataHora();
            if (r.getLatitude() != null && r.getLongitude() != null) {
                d += "\nLocal: " + String.format("%.5f, %.5f", r.getLatitude(), r.getLongitude());
            } else {
                d += "\nLocal: nao registrado";
            }
            detalhe.setText(d);
        }
        return convertView;
    }
}
