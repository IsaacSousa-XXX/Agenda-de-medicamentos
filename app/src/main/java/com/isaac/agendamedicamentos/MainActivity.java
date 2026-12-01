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
import com.isaac.agendamedicamentos.model.Medicamento;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listMedicamentos;
    private Button btnNovoMedicamento;
    private MedicamentoDAO dao;
    private List<Medicamento> medicamentos = new ArrayList<>();
    private ArrayAdapter<Medicamento> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listMedicamentos = findViewById(R.id.listMedicamentos);
        btnNovoMedicamento = findViewById(R.id.btnNovoMedicamento);
        dao = new MedicamentoDAO(this);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, medicamentos);
        listMedicamentos.setAdapter(adapter);

        btnNovoMedicamento.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CadastroMedicamentoActivity.class);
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
            confirmarExclusao(selecionado);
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
