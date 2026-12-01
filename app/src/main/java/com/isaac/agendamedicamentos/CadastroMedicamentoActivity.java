package com.isaac.agendamedicamentos;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.isaac.agendamedicamentos.db.HorarioDAO;
import com.isaac.agendamedicamentos.db.MedicamentoDAO;
import com.isaac.agendamedicamentos.model.Horario;
import com.isaac.agendamedicamentos.model.Medicamento;
import com.isaac.agendamedicamentos.util.AlarmeUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CadastroMedicamentoActivity extends AppCompatActivity {

    private EditText edtNome, edtDose, edtForma, edtObservacoes;
    private TextView txtHorarios;
    private Button btnSalvar, btnAdicionarHorario;
    private MedicamentoDAO dao;
    private HorarioDAO horarioDAO;
    private Medicamento medicamentoEditando;
    private final List<Horario> horariosPendentes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_medicamento);

        edtNome = findViewById(R.id.edtNome);
        edtDose = findViewById(R.id.edtDose);
        edtForma = findViewById(R.id.edtForma);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        txtHorarios = findViewById(R.id.txtHorarios);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnAdicionarHorario = findViewById(R.id.btnAdicionarHorario);

        dao = new MedicamentoDAO(this);
        horarioDAO = new HorarioDAO(this);

        Object extra = getIntent().getSerializableExtra("medicamento");
        if (extra instanceof Medicamento) {
            medicamentoEditando = (Medicamento) extra;
            preencherCampos(medicamentoEditando);
            btnSalvar.setText("Atualizar");
            carregarHorariosExistentes();
        }

        btnAdicionarHorario.setOnClickListener(v -> abrirSeletorHorario());
        btnSalvar.setOnClickListener(v -> salvar());
    }

    private void preencherCampos(Medicamento m) {
        edtNome.setText(m.getNome());
        edtDose.setText(m.getDose());
        edtForma.setText(m.getForma());
        edtObservacoes.setText(m.getObservacoes());
    }

    private void carregarHorariosExistentes() {
        horariosPendentes.clear();
        horariosPendentes.addAll(horarioDAO.listarPorMedicamento(medicamentoEditando.getId()));
        atualizarTextoHorarios();
    }

    private void abrirSeletorHorario() {
        Calendar c = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            Horario h = new Horario();
            h.setHora(hourOfDay);
            h.setMinuto(minute);
            h.setAtivo(1);
            if (medicamentoEditando != null) {
                h.setMedicamentoId(medicamentoEditando.getId());
                long id = horarioDAO.inserir(h);
                h.setId(id);
                AlarmeUtil.agendar(this, medicamentoEditando, h);
                Toast.makeText(this, "Horario adicionado", Toast.LENGTH_SHORT).show();
            }
            horariosPendentes.add(h);
            atualizarTextoHorarios();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true);
        dialog.show();
    }

    private void atualizarTextoHorarios() {
        if (horariosPendentes.isEmpty()) {
            txtHorarios.setText("Horarios: nenhum");
            return;
        }
        StringBuilder sb = new StringBuilder("Horarios: ");
        for (int i = 0; i < horariosPendentes.size(); i++) {
            sb.append(horariosPendentes.get(i).getHoraFormatada());
            if (i < horariosPendentes.size() - 1) sb.append(", ");
        }
        txtHorarios.setText(sb.toString());
    }

    private void salvar() {
        String nome = edtNome.getText().toString().trim();
        String dose = edtDose.getText().toString().trim();
        String forma = edtForma.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();

        if (nome.isEmpty()) {
            edtNome.setError("Informe o nome");
            edtNome.requestFocus();
            return;
        }

        if (medicamentoEditando == null) {
            Medicamento novo = new Medicamento(null, nome, dose, forma, observacoes, null, null);
            long id = dao.inserir(novo);
            novo.setId(id);
            for (Horario h : horariosPendentes) {
                h.setMedicamentoId(id);
                long hid = horarioDAO.inserir(h);
                h.setId(hid);
                AlarmeUtil.agendar(this, novo, h);
            }
            Toast.makeText(this, "Medicamento salvo", Toast.LENGTH_SHORT).show();
        } else {
            medicamentoEditando.setNome(nome);
            medicamentoEditando.setDose(dose);
            medicamentoEditando.setForma(forma);
            medicamentoEditando.setObservacoes(observacoes);
            dao.atualizar(medicamentoEditando);
            Toast.makeText(this, "Medicamento atualizado", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
