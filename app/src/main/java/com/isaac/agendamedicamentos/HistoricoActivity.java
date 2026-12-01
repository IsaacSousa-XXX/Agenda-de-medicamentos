package com.isaac.agendamedicamentos;

import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.isaac.agendamedicamentos.adapter.HistoricoAdapter;
import com.isaac.agendamedicamentos.db.RegistroDoseDAO;
import com.isaac.agendamedicamentos.model.RegistroDose;

import java.util.ArrayList;
import java.util.List;

public class HistoricoActivity extends AppCompatActivity {

    private final List<RegistroDose> registros = new ArrayList<>();
    private HistoricoAdapter adapter;
    private RegistroDoseDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        ListView listHistorico = findViewById(R.id.listHistorico);
        dao = new RegistroDoseDAO(this);
        adapter = new HistoricoAdapter(this, registros);
        listHistorico.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        registros.clear();
        registros.addAll(dao.listarTodos());
        adapter.notifyDataSetChanged();
    }
}
