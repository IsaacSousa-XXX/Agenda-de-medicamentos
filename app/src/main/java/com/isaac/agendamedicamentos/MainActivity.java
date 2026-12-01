package com.isaac.agendamedicamentos;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.isaac.agendamedicamentos.adapter.MedicamentoAdapter;
import com.isaac.agendamedicamentos.db.MedicamentoDAO;
import com.isaac.agendamedicamentos.db.RegistroDoseDAO;
import com.isaac.agendamedicamentos.model.Medicamento;
import com.isaac.agendamedicamentos.model.RegistroDose;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final int REQ_LOCATION_PERMISSION = 200;
    private static final int REQ_NOTIFICATION_PERMISSION = 201;

    private ListView listMedicamentos;
    private Button btnNovoMedicamento;
    private Button btnHistorico;
    private Button btnComoUsar;
    private MedicamentoDAO dao;
    private RegistroDoseDAO registroDoseDAO;
    private final List<Medicamento> medicamentos = new ArrayList<>();
    private MedicamentoAdapter adapter;
    private Medicamento medicamentoPendenteLocalizacao;
    private LocationManager locationManager;

    private SensorManager sensorManager;
    private Sensor giroscopio;
    private long ultimoShake = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listMedicamentos = findViewById(R.id.listMedicamentos);
        btnNovoMedicamento = findViewById(R.id.btnNovoMedicamento);
        btnHistorico = findViewById(R.id.btnHistorico);
        btnComoUsar = findViewById(R.id.btnComoUsar);
        dao = new MedicamentoDAO(this);
        registroDoseDAO = new RegistroDoseDAO(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            giroscopio = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        }

        adapter = new MedicamentoAdapter(this, medicamentos);
        listMedicamentos.setAdapter(adapter);

        solicitarPermissaoNotificacao();

        btnNovoMedicamento.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CadastroMedicamentoActivity.class)));
        btnHistorico.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoricoActivity.class)));
        btnComoUsar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ComoUsarActivity.class)));

        listMedicamentos.setOnItemClickListener((parent, view, position, id) -> {
            Medicamento selecionado = medicamentos.get(position);
            Intent intent = new Intent(MainActivity.this, CadastroMedicamentoActivity.class);
            intent.putExtra("medicamento", selecionado);
            startActivity(intent);
        });

        listMedicamentos.setOnItemLongClickListener((parent, view, position, id) -> {
            mostrarOpcoes(medicamentos.get(position));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarMedicamentos();
        if (sensorManager != null && giroscopio != null) {
            sensorManager.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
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
                        iniciarRegistroComLocalizacao(medicamento);
                    } else if (which == 1) {
                        confirmarExclusao(medicamento);
                    }
                })
                .show();
    }

    private void mostrarSelecaoMedicamentoPorShake() {
        if (medicamentos.isEmpty()) {
            Toast.makeText(this, "Cadastre um medicamento primeiro", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] nomes = new String[medicamentos.size()];
        for (int i = 0; i < medicamentos.size(); i++) {
            nomes[i] = medicamentos.get(i).getNome();
        }
        new AlertDialog.Builder(this)
                .setTitle("Qual medicamento voce tomou?")
                .setItems(nomes, (dialog, which) -> iniciarRegistroComLocalizacao(medicamentos.get(which)))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void iniciarRegistroComLocalizacao(Medicamento medicamento) {
        medicamentoPendenteLocalizacao = medicamento;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION_PERMISSION);
            return;
        }
        obterLocalizacaoESalvar();
    }

    private void obterLocalizacaoESalvar() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            salvarRegistroDose(null);
            return;
        }

        try {
            Location ultima = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (ultima == null) ultima = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (ultima != null) {
                salvarRegistroDose(ultima);
                return;
            }

            LocationListener listener = new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    locationManager.removeUpdates(this);
                    salvarRegistroDose(location);
                }
            };
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1, listener);
            Toast.makeText(this, "Obtendo localizacao...", Toast.LENGTH_SHORT).show();

            listMedicamentos.postDelayed(() -> {
                try { locationManager.removeUpdates(listener); } catch (Exception ignored) {}
                if (medicamentoPendenteLocalizacao != null) salvarRegistroDose(null);
            }, 4000);
        } catch (Exception e) {
            salvarRegistroDose(null);
        }
    }

    private void salvarRegistroDose(Location location) {
        if (medicamentoPendenteLocalizacao == null) return;
        Medicamento medicamento = medicamentoPendenteLocalizacao;
        medicamentoPendenteLocalizacao = null;

        RegistroDose registro = new RegistroDose();
        registro.setMedicamentoId(medicamento.getId());
        registro.setNomeMedicamento(medicamento.getNome());
        registro.setDataHora(new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
        if (location != null) {
            registro.setLatitude(location.getLatitude());
            registro.setLongitude(location.getLongitude());
        }
        registroDoseDAO.inserir(registro);
        Toast.makeText(this, location != null ? "Dose de " + medicamento.getNome() + " registrada com localizacao" : "Dose de " + medicamento.getNome() + " registrada", Toast.LENGTH_SHORT).show();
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

    private void solicitarPermissaoNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION_PERMISSION);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obterLocalizacaoESalvar();
            } else {
                salvarRegistroDose(null);
            }
        } else if (requestCode == REQ_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notificacoes ativadas", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GYROSCOPE) return;
        float x = Math.abs(event.values[0]);
        float y = Math.abs(event.values[1]);
        float z = Math.abs(event.values[2]);
        float velocidade = x + y + z;
        if (velocidade > 12f) {
            long agora = System.currentTimeMillis();
            if (agora - ultimoShake < 3000) return;
            ultimoShake = agora;
            runOnUiThread(this::mostrarSelecaoMedicamentoPorShake);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
