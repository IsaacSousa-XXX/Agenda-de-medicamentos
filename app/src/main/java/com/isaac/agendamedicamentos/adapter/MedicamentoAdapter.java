package com.isaac.agendamedicamentos.adapter;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.isaac.agendamedicamentos.R;
import com.isaac.agendamedicamentos.model.Medicamento;

import java.io.File;
import java.util.List;

public class MedicamentoAdapter extends ArrayAdapter<Medicamento> {

    public MedicamentoAdapter(@NonNull Context context, @NonNull List<Medicamento> objetos) {
        super(context, 0, objetos);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_medicamento, parent, false);
        }

        Medicamento m = getItem(position);
        ImageView img = convertView.findViewById(R.id.imgItemMedicamento);
        TextView txtNome = convertView.findViewById(R.id.txtItemNome);
        TextView txtDetalhe = convertView.findViewById(R.id.txtItemDetalhe);

        if (m != null) {
            txtNome.setText(m.getNome());
            String detalhe = "";
            if (m.getDose() != null && !m.getDose().trim().isEmpty()) detalhe += m.getDose();
            if (m.getForma() != null && !m.getForma().trim().isEmpty()) {
                if (!detalhe.isEmpty()) detalhe += " • ";
                detalhe += m.getForma();
            }
            if (detalhe.isEmpty()) detalhe = "Sem detalhes";
            txtDetalhe.setText(detalhe);

            if (m.getFotoPath() != null && !m.getFotoPath().isEmpty() && new File(m.getFotoPath()).exists()) {
                img.setImageBitmap(BitmapFactory.decodeFile(m.getFotoPath()));
            } else {
                img.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
        return convertView;
    }
}
