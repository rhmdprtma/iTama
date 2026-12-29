package com.tama.itama;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class SafariActivity extends Activity {

    private WebView web;
    private EditText alamat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                alamat.setText(url);
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        root.addView(web, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout bawah = new LinearLayout(this);
        bawah.setOrientation(LinearLayout.VERTICAL);
        bawah.setBackgroundColor(Color.parseColor("#F2F2F7"));
        bawah.setPadding(dp(16), dp(10), dp(16), dp(24));

        alamat = new EditText(this);
        alamat.setHint("Cari atau masukkan nama situs web");
        alamat.setTextSize(16);
        alamat.setTextColor(Color.BLACK);
        alamat.setGravity(Gravity.CENTER);
        alamat.setSingleLine(true);
        alamat.setSelectAllOnFocus(true);
        alamat.setImeOptions(EditorInfo.IME_ACTION_GO);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#E3E3E8"));
        bg.setCornerRadius(dp(12));
        alamat.setBackground(bg);
        alamat.setPadding(dp(14), dp(10), dp(14), dp(10));
        bawah.addView(alamat);

        LinearLayout tombol = new LinearLayout(this);
        tombol.setPadding(0, dp(8), 0, 0);
        String[] ikon = {"‹", "›", "↻", "⌂"};
        for (int i = 0; i < ikon.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(ikon[i]);
            t.setTextSize(24);
            t.setTextColor(Color.parseColor("#007AFF"));
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> {
                if (idx == 0 && web.canGoBack()) web.goBack();
                if (idx == 1 && web.canGoForward()) web.goForward();
                if (idx == 2) web.reload();
                if (idx == 3) web.loadUrl("https://www.google.com");
            });
            tombol.addView(t, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        }
        bawah.addView(tombol);
        root.addView(bawah);

        alamat.setOnEditorActionListener((v, actionId, event) -> {
            buka(alamat.getText().toString().trim());
            return true;
        });

        setContentView(root);
        web.loadUrl("https://www.google.com");
    }

    private void buka(String teks) {
        if (teks.isEmpty()) return;
        if (teks.contains(".") && !teks.contains(" ")) {
            if (!teks.startsWith("http")) teks = "https://" + teks;
            web.loadUrl(teks);
        } else {
            try {
                web.loadUrl("https://www.google.com/search?q="
                        + URLEncoder.encode(teks, "UTF-8"));
            } catch (UnsupportedEncodingException ignored) {
            }
        }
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
