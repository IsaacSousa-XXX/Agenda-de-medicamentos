package com.isaac.agendamedicamentos;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.isaac.agendamedicamentos.db.HorarioDAO;
import com.isaac.agendamedicamentos.db.MedicamentoDAO;
import com.isaac.agendamedicamentos.model.Horario;
import com.isaac.agendamedicamentos.model.Medicamento;
import com.isaac.agendamedicamentos.util.AlarmeUtil;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CadastroMedicamentoActivity extends AppCompatActivity {

    private static final int REQ_CAMERA = 100;
    private static final int REQ_CAMERA_PERMISSION = 101;

    private EditText edtNome, edtDose, edtForma, edtObservacoes;
    private TextView txtHorarios;
    private ImageView imgMedicamento;
    private Button btnSalvar, btnAdicionarHorario, btnTirarFoto;
    private MedicamentoDAO dao;
    private HorarioDAO horarioDAO;
    private Medicamento medicamentoEditando;
    private final List<Horario> horariosPendentes = new ArrayList<>();
    private String fotoPathAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_medicamento);

        edtNome = findViewById(R.id.edtNome);
        edtDose = findViewById(R.id.edtDose);
        edtForma = findViewById(R.id.edtForma);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        txtHorarios = findViewById(R.id.txtHorarios);
        imgMedicamento = findViewById(R.id.imgMedicamento);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnAdicionarHorario = findViewById(R.id.btnAdicionarHorario);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);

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
        btnTirarFoto.setOnClickListener(v -> verificarPermissaoCamera());
        btnSalvar.setOnClickListener(v -> salvar());
    }

    private void preencherCampos(Medicamento m) {
        edtNome.setText(m.getNome());
        edtDose.setText(m.getDose());
        edtForma.setText(m.getForma());
        edtObservacoes.setText(m.getObservacoes());
        fotoPathAtual = m.getFotoPath();
        carregarFoto(fotoPathAtual);
    }

    private void carregarFoto(String path) {
        if (path == null || path.trim().isEmpty()) return;
        File f = new File(path);
        if (f.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            imgMedicamento.setImageBitmap(bitmap);
        }
    }

    private void verificarPermissaoCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQ_CAMERA_PERMISSION);
        } else {
            abrirCamera();
        }
    }

    private void abrirCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQ_CAMERA);
        } else {
            Toast.makeText(this, "Camera nao disponivel", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirCamera();
            } else {
                Toast.makeText(this, "Permissao da camera negada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAMERA && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            Bitmap imagem = (Bitmap) (extras != null ? extras.get("data") : null);
            if (imagem != null) {
                imgMedicamento.setImageBitmap(imagem);
                fotoPathAtual = salvarImagem(imagem);
            }
        }
    }

    private String salvarImagem(Bitmap bitmap) {
        try {
            File dir = new File(getFilesDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File arquivo = new File(dir, "med_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(arquivo);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.flush();
            fos.close();
            return arquivo.getAbsolutePath();
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao salvar foto", Toast.LENGTH_SHORT).show();
            return null;
        }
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
            Medicamento novo = new Medicamento(null, nome, dose, forma, observacoes, fotoPathAtual, null);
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
            medicamentoEditando.setFotoPath(fotoPathAtual);
            dao.atualizar(medicamentoEditando);
            Toast.makeText(this, "Medicamento atualizado", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
