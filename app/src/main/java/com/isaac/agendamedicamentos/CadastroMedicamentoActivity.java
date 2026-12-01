package com.isaac.agendamedicamentos;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CadastroMedicamentoActivity extends AppCompatActivity {

    private static final int REQ_CAMERA = 100;
    private static final int REQ_CAMERA_PERMISSION = 101;
    private static final int REQ_AUDIO_PERMISSION = 102;

    private EditText edtNome, edtDose, edtForma, edtObservacoes;
    private TextView txtHorarios, txtInfoInternet;
    private ImageView imgMedicamento;
    private Button btnSalvar, btnAdicionarHorario, btnTirarFoto, btnGravarAudio, btnOuvirAudio, btnBuscarInfo;
    private MedicamentoDAO dao;
    private HorarioDAO horarioDAO;
    private Medicamento medicamentoEditando;
    private final List<Horario> horariosPendentes = new ArrayList<>();
    private String fotoPathAtual;
    private String audioPathAtual;
    private MediaRecorder mediaRecorder;
    private boolean gravando = false;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_medicamento);

        edtNome = findViewById(R.id.edtNome);
        edtDose = findViewById(R.id.edtDose);
        edtForma = findViewById(R.id.edtForma);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        txtHorarios = findViewById(R.id.txtHorarios);
        txtInfoInternet = findViewById(R.id.txtInfoInternet);
        imgMedicamento = findViewById(R.id.imgMedicamento);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnAdicionarHorario = findViewById(R.id.btnAdicionarHorario);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);
        btnGravarAudio = findViewById(R.id.btnGravarAudio);
        btnOuvirAudio = findViewById(R.id.btnOuvirAudio);
        btnBuscarInfo = findViewById(R.id.btnBuscarInfo);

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
        btnGravarAudio.setOnClickListener(v -> alternarGravacao());
        btnOuvirAudio.setOnClickListener(v -> tocarAudio());
        btnBuscarInfo.setOnClickListener(v -> buscarInformacoesInternet());
        btnSalvar.setOnClickListener(v -> salvar());
        checarPermissaoNotificacao();
    }

    private void preencherCampos(Medicamento m) {
        edtNome.setText(m.getNome());
        edtDose.setText(m.getDose());
        edtForma.setText(m.getForma());
        edtObservacoes.setText(m.getObservacoes());
        fotoPathAtual = m.getFotoPath();
        audioPathAtual = m.getAudioPath();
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

    private void alternarGravacao() {
        if (gravando) {
            pararGravacao();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO_PERMISSION);
            } else {
                iniciarGravacao();
            }
        }
    }

    private void iniciarGravacao() {
        try {
            File dir = new File(getFilesDir(), "audios");
            if (!dir.exists()) dir.mkdirs();
            File arquivo = new File(dir, "nota_" + System.currentTimeMillis() + ".3gp");
            audioPathAtual = arquivo.getAbsolutePath();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(audioPathAtual);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.prepare();
            mediaRecorder.start();
            gravando = true;
            btnGravarAudio.setText("Parar gravacao");
            Toast.makeText(this, "Gravando...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            gravando = false;
            audioPathAtual = null;
            Toast.makeText(this, "Erro ao iniciar gravacao", Toast.LENGTH_SHORT).show();
        }
    }

    private void pararGravacao() {
        try {
            mediaRecorder.stop();
            mediaRecorder.release();
        } catch (Exception ignored) {
        }
        mediaRecorder = null;
        gravando = false;
        btnGravarAudio.setText("Gravar nota de voz");
        Toast.makeText(this, "Nota de voz salva", Toast.LENGTH_SHORT).show();
    }

    private void tocarAudio() {
        if (audioPathAtual == null || audioPathAtual.trim().isEmpty()) {
            Toast.makeText(this, "Nenhuma nota de voz", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            MediaPlayer player = new MediaPlayer();
            player.setDataSource(audioPathAtual);
            player.prepare();
            player.start();
            player.setOnCompletionListener(MediaPlayer::release);
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao tocar audio", Toast.LENGTH_SHORT).show();
        }
    }

    private void buscarInformacoesInternet() {
        String nome = edtNome.getText().toString().trim();
        if (nome.isEmpty()) {
            edtNome.setError("Informe o nome para buscar");
            edtNome.requestFocus();
            return;
        }
        txtInfoInternet.setText("Buscando informacoes na internet...");
        executor.execute(() -> {
            String resultado;
            HttpURLConnection conn = null;
            try {
                String termo = nome.replace(" ", "_");
                String q = URLEncoder.encode(termo, "UTF-8");
                String urlStr = "https://pt.wikipedia.org/api/rest_v1/page/summary/" + q;
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "AgendaMedicamentos/1.0 (Android)");

                int code = conn.getResponseCode();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                        code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                if (code >= 200 && code < 300) {
                    JSONObject json = new JSONObject(sb.toString());
                    String titulo = json.optString("title", nome);
                    String descricao = json.optString("extract", "");
                    if (descricao == null || descricao.trim().isEmpty()) {
                        resultado = "Encontrado na Wikipedia: " + titulo + "\nSem resumo disponivel.";
                    } else {
                        resultado = "Fonte: Wikipedia (pt)\n" + titulo + "\n\n" + limitar(descricao, 500);
                    }
                } else if (code == 404) {
                    resultado = "Nao encontrei informacoes sobre '" + nome + "' na Wikipedia. Tente outro nome ou busque manualmente.";
                } else {
                    resultado = "Nao foi possivel buscar agora (codigo " + code + "). Verifique sua conexao.";
                }
            } catch (Exception e) {
                resultado = "Erro ao buscar na internet. Verifique sua conexao e tente novamente.";
            } finally {
                if (conn != null) conn.disconnect();
            }

            String finalResultado = resultado;
            runOnUiThread(() -> txtInfoInternet.setText(finalResultado));
        });
    }

    private String primeiroTexto(JSONObject item, String chave) {
        JSONArray arr = item.optJSONArray(chave);
        if (arr != null && arr.length() > 0) {
            return arr.optString(0, null);
        }
        return null;
    }

    private String limitar(String texto, int max) {
        if (texto == null) return "";
        texto = texto.replaceAll("\\s+", " ").trim();
        if (texto.length() <= max) return texto;
        return texto.substring(0, max) + "...";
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
        } else if (requestCode == REQ_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                iniciarGravacao();
            } else {
                Toast.makeText(this, "Permissao do microfone negada", Toast.LENGTH_SHORT).show();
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

    private void checarPermissaoNotificacao() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 103);
            }
        }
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
                Toast.makeText(this, "Horario adicionado e lembrete agendado", Toast.LENGTH_SHORT).show();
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

        if (gravando) {
            pararGravacao();
        }

        if (medicamentoEditando == null) {
            Medicamento novo = new Medicamento(null, nome, dose, forma, observacoes, fotoPathAtual, audioPathAtual);
            long id = dao.inserir(novo);
            novo.setId(id);
            for (Horario h : horariosPendentes) {
                h.setMedicamentoId(id);
                long hid = horarioDAO.inserir(h);
                h.setId(hid);
                AlarmeUtil.agendar(this, novo, h);
            }
            Toast.makeText(this, "Medicamento salvo e lembretes agendados", Toast.LENGTH_SHORT).show();
        } else {
            medicamentoEditando.setNome(nome);
            medicamentoEditando.setDose(dose);
            medicamentoEditando.setForma(forma);
            medicamentoEditando.setObservacoes(observacoes);
            medicamentoEditando.setFotoPath(fotoPathAtual);
            medicamentoEditando.setAudioPath(audioPathAtual);
            dao.atualizar(medicamentoEditando);
            Toast.makeText(this, "Medicamento atualizado", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (gravando) {
            pararGravacao();
        }
    }
}
