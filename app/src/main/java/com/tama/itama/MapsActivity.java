package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class MapsActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("https://www.openstreetmap.org/#map=5/-2.5/118");
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout atas = new LinearLayout(this);
        atas.setOrientation(LinearLayout.HORIZONTAL);
        atas.setGravity(Gravity.CENTER_VERTICAL);
        atas.setPadding(dp(16), dp(48), dp(16), dp(8));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(12));
        atas.setBackground(bg);

        EditText cari = new EditText(this);
        cari.setHint("Cari tempat atau alamat");
        cari.setTextSize(16);
        cari.setTextColor(Color.BLACK);
        cari.setBackgroundColor(Color.TRANSPARENT);
        cari.setSingleLine(true);
        cari.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        atas.addView(cari, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView tombol = new TextView(this);
        tombol.setText("Cari");
        tombol.setTextSize(16);
        tombol.setTextColor(Color.parseColor("#007AFF"));
        tombol.setTypeface(Typeface.DEFAULT_BOLD);
        tombol.setPadding(dp(12), dp(8), dp(4), dp(8));
        atas.addView(tombol);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(12);
        lp.rightMargin = dp(12);
        lp.topMargin = dp(40);
        root.addView(atas, lp);

        Runnable pencarian = () -> {
            String q = cari.getText().toString().trim();
            if (q.isEmpty()) return;
            try {
                web.loadUrl("https://www.openstreetmap.org/search?query="
                        + URLEncoder.encode(q, "UTF-8"));
            } catch (UnsupportedEncodingException ignored) {
            }
        };
        tombol.setOnClickListener(v -> pencarian.run());
        cari.setOnEditorActionListener((v, actionId, event) -> {
            pencarian.run();
            return true;
        });

        setContentView(root);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
