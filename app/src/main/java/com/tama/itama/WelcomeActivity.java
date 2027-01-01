package com.tama.itama;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class WelcomeActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);
        layout.setBackgroundColor(Color.BLACK);

        TextView judul = new TextView(this);
        judul.setText("iTama");
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(42);
        judul.setGravity(Gravity.CENTER);
        layout.addView(judul);

        TextView sub = new TextView(this);
        sub.setText("v1.6.0");
        sub.setTextColor(Color.GRAY);
        sub.setTextSize(16);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, 60);
        layout.addView(sub);

        Button btnMode = buatTombol("Aktifkan Mode iPhone");
        btnMode.setOnClickListener(v -> aktifkanModeIphone());
        layout.addView(btnMode);

        Button btnWallpaper = buatTombol("Wallpaper & Pengaturan");
        btnWallpaper.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        layout.addView(btnWallpaper);

        Button btnAbout = buatTombol("Semangat & About");
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
        layout.addView(btnAbout);

        setContentView(layout);
    }

    private Button buatTombol(String teks) {
        Button b = new Button(this);
        b.setText(teks);
        b.setAllCaps(false);
        b.setTextSize(17);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 14, 0, 14);
        b.setLayoutParams(p);
        return b;
    }

    private void aktifkanModeIphone() {
        RoleManager rm = (RoleManager) getSystemService(ROLE_SERVICE);
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)
                && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
            startActivityForResult(
                    rm.createRequestRoleIntent(RoleManager.ROLE_HOME), 1);
        } else {
            startActivity(new Intent(this, MainActivity.class));
            Toast.makeText(this, "Mode iPhone aktif", Toast.LENGTH_SHORT).show();
        }
    }
}
