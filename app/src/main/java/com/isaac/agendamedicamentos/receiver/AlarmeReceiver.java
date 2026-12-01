package com.isaac.agendamedicamentos.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.isaac.agendamedicamentos.MainActivity;
import com.isaac.agendamedicamentos.R;

public class AlarmeReceiver extends BroadcastReceiver {

    public static final String CANAL_ID = "lembretes_medicamentos";

    @Override
    public void onReceive(Context context, Intent intent) {
        String nome = intent.getStringExtra("medicamento_nome");
        String dose = intent.getStringExtra("medicamento_dose");
        long medicamentoId = intent.getLongExtra("medicamento_id", -1);
        long horarioId = intent.getLongExtra("horario_id", -1);

        criarCanal(context);

        Intent abrirIntent = new Intent(context, MainActivity.class);
        abrirIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent abrirApp = PendingIntent.getActivity(
                context,
                (int) (medicamentoId + horarioId + 1000),
                abrirIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String titulo = "Hora do seu medicamento";
        String texto = "Está na hora de tomar " + (nome != null ? nome : "seu medicamento");
        if (dose != null && !dose.trim().isEmpty()) {
            texto += " (" + dose + ")";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto + "\nToque para abrir a agenda e registrar a dose."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(abrirApp)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        int notificationId = (int) (Math.abs(medicamentoId * 10000 + horarioId) % Integer.MAX_VALUE);
        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }

    private void criarCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID,
                    "Lembretes de medicamentos",
                    NotificationManager.IMPORTANCE_HIGH
            );
            canal.setDescription("Avisos para lembrar de tomar medicamentos");
            canal.enableVibration(true);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(canal);
            }
        }
    }
}
