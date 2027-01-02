package com.tama.itama;

import android.app.Notification;
import android.content.Intent;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

public class NotifService extends NotificationListenerService {

    // Notifikasi terakhir, dibaca IslandService
    public static String paketTerakhir = "";
    public static String judulTerakhir = "";
    public static String isiTerakhir = "";
    public static long waktuTerakhir = 0;

    // Musik yang lagi jalan
    public static String lagu = "";
    public static String artis = "";
    public static String paketMusik = "";
    public static boolean adaMusik = false;

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        if (getPackageName().equals(sbn.getPackageName())) return;

        Notification n = sbn.getNotification();
        if (n == null || n.extras == null) return;
        Bundle e = n.extras;

        CharSequence judul = e.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence isi = e.getCharSequence(Notification.EXTRA_TEXT);
        if (judul == null && isi == null) return;

        // Notifikasi pemutar musik punya media session
        boolean musik = e.containsKey(Notification.EXTRA_MEDIA_SESSION)
                || Notification.CATEGORY_TRANSPORT.equals(n.category);

        if (musik) {
            lagu = judul == null ? "" : judul.toString();
            artis = isi == null ? "" : isi.toString();
            paketMusik = sbn.getPackageName();
            adaMusik = true;
            kabariIsland("com.tama.itama.MUSIK");
        } else {
            paketTerakhir = sbn.getPackageName();
            judulTerakhir = judul == null ? "" : judul.toString();
            isiTerakhir = isi == null ? "" : isi.toString();
            waktuTerakhir = System.currentTimeMillis();
            kabariIsland("com.tama.itama.NOTIF_MASUK");
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sbn == null) return;
        // Notifikasi musiknya hilang, musik dianggap berhenti
        if (adaMusik && sbn.getPackageName().equals(paketMusik)) {
            Notification n = sbn.getNotification();
            boolean musik = n != null && n.extras != null
                    && (n.extras.containsKey(Notification.EXTRA_MEDIA_SESSION)
                    || Notification.CATEGORY_TRANSPORT.equals(n.category));
            if (musik) {
                adaMusik = false;
                lagu = "";
                artis = "";
                paketMusik = "";
                kabariIsland("com.tama.itama.MUSIK_BERHENTI");
            }
        }
    }

    private void kabariIsland(String aksi) {
        Intent i = new Intent(this, IslandService.class);
        i.setAction(aksi);
        try {
            startService(i);
        } catch (Exception ex) {
            // Island lagi mati, biarin aja
        }
    }
}
