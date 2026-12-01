package com.isaac.agendamedicamentos;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.isaac.agendamedicamentos.db.MedicamentoDAO;
import com.isaac.agendamedicamentos.model.Medicamento;

public class CadastroMedicamentoActivity extends AppCompatActivity {

    private EditText edtNome, edtDose, edtForma, edtObservacoes;
    private Button btnSalvar;
    private MedicamentoDAO dao;
    private Medicamento medicamentoEditando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_medicamento);

        edtNome = findViewById(R.id.edtNome);
        edtDose = findViewById(R.id.edtDose);
        edtForma = findViewById(R.id.edtForma);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        btnSalvar = findViewById(R.id.btnSalvar);

        dao = new MedicamentoDAO(this);

        Object extra = getIntent().getSerializableExtra("medicamento");
        if (extra instanceof Medicamento) {
            medicamentoEditando = (Medicamento) extra;
            preencherCampos(medicamentoEditando);
            btnSalvar.setText("Atualizar");
        }

        btnSalvar.setOnClickListener(v -> salvar());
    }

    private void preencherCampos(Medicamento m) {
        edtNome.setText(m.getNome());
        edtDose.setText(m.getDose());
        edtForma.setText(m.getForma());
        edtObservacoes.setText(m.getObservacoes());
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
            dao.inserir(novo);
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
