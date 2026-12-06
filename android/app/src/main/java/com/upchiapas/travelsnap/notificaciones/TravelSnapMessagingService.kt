package com.upchiapas.travelsnap.notificaciones

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.upchiapas.travelsnap.MainActivity
import com.upchiapas.travelsnap.R
import com.upchiapas.travelsnap.TravelSnapApp
import com.upchiapas.travelsnap.domain.repository.DispositivoRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class TravelSnapMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var dispositivo: DispositivoRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Firebase cambio el token del telefono: se vuelve a registrar en el servidor
    override fun onNewToken(token: String) {
        scope.launch { dispositivo.registrar() }
    }

    // Llega con la app abierta (con la app cerrada la muestra el sistema solo)
    override fun onMessageReceived(mensaje: RemoteMessage) {
        val titulo = mensaje.notification?.title ?: "TravelSnap"
        val texto = mensaje.notification?.body ?: return

        val permitido = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!permitido) return

        // al tocarla abre la app en el detalle del lugar
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            mensaje.data["lugarId"]?.let { putExtra("lugarId", it) }
        }
        val pendiente = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(this, TravelSnapApp.CANAL_LUGARES)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()
        NotificationManagerCompat.from(this).notify(System.currentTimeMillis().toInt(), notificacion)
    }
}
