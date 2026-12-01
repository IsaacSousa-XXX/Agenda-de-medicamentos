package com.isaac.agendamedicamentos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.isaac.agendamedicamentos.db.MedicamentoDAO;
import com.isaac.agendamedicamentos.db.RegistroDoseDAO;
import com.isaac.agendamedicamentos.model.Medicamento;
import com.isaac.agendamedicamentos.model.RegistroDose;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ListView listMedicamentos;
    private Button btnNovoMedicamento;
    private Button btnHistorico;
    private MedicamentoDAO dao;
    private RegistroDoseDAO registroDoseDAO;
    private final List<Medicamento> medicamentos = new ArrayList<>();
    private ArrayAdapter<Medicamento> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listMedicamentos = findViewById(R.id.listMedicamentos);
        btnNovoMedicamento = findViewById(R.id.btnNovoMedicamento);
        btnHistorico = findViewById(R.id.btnHistorico);
        dao = new MedicamentoDAO(this);
        registroDoseDAO = new RegistroDoseDAO(this);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, medicamentos);
        listMedicamentos.setAdapter(adapter);

        btnNovoMedicamento.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroMedicamentoActivity.class);
            startActivity(intent);
        });

        btnHistorico.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoricoActivity.class);
            startActivity(intent);
        });

        listMedicamentos.setOnItemClickListener((parent, view, position, id) -> {
            Medicamento selecionado = medicamentos.get(position);
            Intent intent = new Intent(MainActivity.this, CadastroMedicamentoActivity.class);
            intent.putExtra("medicamento", selecionado);
            startActivity(intent);
        });

        listMedicamentos.setOnItemLongClickListener((parent, view, position, id) -> {
            Medicamento selecionado = medicamentos.get(position);
            mostrarOpcoes(selecionado);
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarMedicamentos();
    }

    private void carregarMedicamentos() {
        medicamentos.clear();
        medicamentos.addAll(dao.listarTodos());
        adapter.notifyDataSetChanged();
    }

    private void mostrarOpcoes(Medicamento medicamento) {
        String[] opcoes = {"Marcar dose tomada", "Excluir"};
        new AlertDialog.Builder(this)
                .setTitle(medicamento.getNome())
                .setItems(opcoes, (dialog, which) -> {
                    if (which == 0) {
                        registrarDose(medicamento);
                    } else if (which == 1) {
                        confirmarExclusao(medicamento);
                    }
                })
                .show();
    }

    private void registrarDose(Medicamento medicamento) {
        RegistroDose registro = new RegistroDose();
        registro.setMedicamentoId(medicamento.getId());
        registro.setNomeMedicamento(medicamento.getNome());
        String dataHora = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        registro.setDataHora(dataHora);
        registroDoseDAO.inserir(registro);
        Toast.makeText(this, "Dose registrada", Toast.LENGTH_SHORT).show();
    }

    private void confirmarExclusao(Medicamento medicamento) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir medicamento")
                .setMessage("Deseja excluir " + medicamento.getNome() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    dao.excluir(medicamento.getId());
                    carregarMedicamentos();
                    Toast.makeText(this, "Medicamento excluido", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
