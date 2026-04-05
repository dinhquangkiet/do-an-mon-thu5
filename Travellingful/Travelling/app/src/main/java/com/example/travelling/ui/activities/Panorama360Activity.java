package com.example.travelling.ui.activities;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.travelling.R;
import com.example.travelling.utils.Panorama360Catalog;

import org.json.JSONObject;

public class Panorama360Activity extends AppCompatActivity {
    public static final String EXTRA_PANORAMA_URL = "extra_panorama_url";
    public static final String EXTRA_PLACE_NAME = "extra_place_name";

    private WebView webViewPanorama;
    private ProgressBar progressPanorama;
    private TextView textPanoramaHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panorama_360);

        initViews();
        setupToolbar();

        String panoramaUrl = getIntent().getStringExtra(EXTRA_PANORAMA_URL);
        String placeName = getIntent().getStringExtra(EXTRA_PLACE_NAME);

        if (panoramaUrl == null || panoramaUrl.trim().isEmpty()) {
            Toast.makeText(this, "Khong tim thay noi dung 360 cho dia diem nay.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupWebView(panoramaUrl, placeName == null ? "Panorama 360" : placeName);
    }

    private void initViews() {
        webViewPanorama = findViewById(R.id.webViewPanorama);
        progressPanorama = findViewById(R.id.progressPanorama);
        textPanoramaHint = findViewById(R.id.textPanoramaHint);
    }

    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Tham quan 360");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupWebView(String panoramaUrl, String placeName) {
        boolean isPanoramaImage = Panorama360Catalog.isPanoramaImageUrl(panoramaUrl);

        WebSettings settings = webViewPanorama.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webViewPanorama.setWebChromeClient(new WebChromeClient());
        webViewPanorama.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                progressPanorama.setVisibility(View.GONE);
                textPanoramaHint.setText(isPanoramaImage
                        ? "Keo de xoay, pinch de phong to hoac thu nho."
                        : "Keo, cham va cuon de tuong tac voi tour 360.");
            }
        });

        textPanoramaHint.setText((isPanoramaImage ? "Dang tai anh 360 cho " : "Dang mo tour 360 cho ") + placeName);
        if (isPanoramaImage) {
            String htmlContent = buildViewerHtml(placeName, panoramaUrl);
            webViewPanorama.loadDataWithBaseURL("https://cdn.jsdelivr.net/", htmlContent, "text/html", "utf-8", null);
            return;
        }

        webViewPanorama.loadUrl(panoramaUrl);
    }

    private String buildViewerHtml(String title, String panoramaUrl) {
        String safeTitle = JSONObject.quote(title);
        String safePanoramaUrl = JSONObject.quote(panoramaUrl);

        return "<!DOCTYPE html>"
                + "<html><head>"
                + "<meta charset='utf-8'/>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'/>"
                + "<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/pannellum@2.5.6/build/pannellum.css'/>"
                + "<style>"
                + "html,body{margin:0;height:100%;background:#000;font-family:sans-serif;}"
                + "#panorama{width:100%;height:100%;}"
                + ".pnlm-about-msg{display:none!important;}"
                + "</style>"
                + "</head><body>"
                + "<div id='panorama'></div>"
                + "<script src='https://cdn.jsdelivr.net/npm/pannellum@2.5.6/build/pannellum.js'></script>"
                + "<script>"
                + "window.addEventListener('load', function(){"
                + "pannellum.viewer('panorama', {"
                + "type:'equirectangular',"
                + "panorama:" + safePanoramaUrl + ","
                + "autoLoad:true,"
                + "showControls:true,"
                + "compass:false,"
                + "title:" + safeTitle
                + "});"
                + "});"
                + "</script>"
                + "</body></html>";
    }

    @Override
    protected void onDestroy() {
        if (webViewPanorama != null) {
            webViewPanorama.destroy();
        }
        super.onDestroy();
    }
}
