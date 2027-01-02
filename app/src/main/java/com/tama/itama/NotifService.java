package com.tama.itama;

import android.app.Notification;
import android.content.Intent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NotifService extends NotificationListenerService {

    // Notifikasi terakhir, dibaca IslandService nanti
    public static String paketTerakhir = "";
    public static String judulTerakhir = "";
    public static String isiTerakhir = "";
    public static long waktuTerakhir = 0;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        // Notifikasi iTama sendiri jangan ditampilin
        if (getPackageName().equals(sbn.getPackageName())) return;

        Notification n = sbn.getNotification();
        if (n == null || n.extras == null) return;
        Bundle e = n.extras;

        CharSequence judul = e.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence isi = e.getCharSequence(Notification.EXTRA_TEXT);
        if (judul == null && isi == null) return;

        paketTerakhir = sbn.getPackageName();
        judulTerakhir = judul == null ? "" : judul.toString();
        isiTerakhir = isi == null ? "" : isi.toString();
        waktuTerakhir = System.currentTimeMillis();

        // Kabarin island ada notifikasi masuk
        Intent i = new Intent(this, IslandService.class);
        i.setAction("com.tama.itama.NOTIF_MASUK");
        try {
            startService(i);
        } catch (Exception ex) {
            // Island lagi mati, biarin aja
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        // Nanti buat musik berhenti
    }
}
