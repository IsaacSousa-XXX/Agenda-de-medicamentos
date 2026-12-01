package com.isaac.agendamedicamentos.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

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

        String texto = "Hora de tomar " + (nome != null ? nome : "seu medicamento");
        if (dose != null && !dose.trim().isEmpty()) {
            texto += " - " + dose;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Lembrete de medicamento")
                .setContentText(texto)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(abrirApp);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        int notificationId = (int) (medicamentoId * 10000 + horarioId);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }

    private void criarCanal(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID,
                    "Lembretes de medicamentos",
                    NotificationManager.IMPORTANCE_HIGH
            );
            canal.setDescription("Notificacoes para lembrar de tomar medicamentos");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(canal);
            }
        }
    }
}
