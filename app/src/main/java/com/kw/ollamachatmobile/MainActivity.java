package com.kw.ollamachatmobile;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class MainActivity extends Activity {
    private static final String PREFS = "ollama_mobile_prefs";
    private static final String KEY_SERVER_URL = "server_url";
    private static final int FILE_CHOOSER_REQUEST = 5010;
    private static final int QR_PERMISSION_REQUEST = 6021;

    private WebView webView;
    private ProgressBar progressBar;
    private ValueCallback<Uri[]> filePathCallback;
    private String serverUrl;
    private EditText setupUrlBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        serverUrl = getPrefs().getString(KEY_SERVER_URL, "");
        if (serverUrl == null || serverUrl.trim().isEmpty()) {
            showSetupScreen();
        } else {
            showWebClient(serverUrl);
        }
    }

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private TextView label(String text, int size, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        return tv;
    }

    private Button makeButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundColor(bg);
        return b;
    }

    private void showSetupScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(11, 11, 15));

        TextView title = label("Ollama Chat", 30, Color.WHITE);
        title.setPadding(0, 0, 0, dp(8));
        root.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = label("Connect to your Web Access server", 15, Color.rgb(180, 180, 190));
        subtitle.setPadding(0, 0, 0, dp(24));
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        setupUrlBox = new EditText(this);
        setupUrlBox.setSingleLine(true);
        setupUrlBox.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        setupUrlBox.setImeOptions(EditorInfo.IME_ACTION_DONE);
        setupUrlBox.setHint("http://192.168.1.50:5050");
        setupUrlBox.setTextColor(Color.WHITE);
        setupUrlBox.setHintTextColor(Color.rgb(130, 130, 140));
        setupUrlBox.setTextSize(16);
        setupUrlBox.setPadding(dp(14), dp(12), dp(14), dp(12));
        setupUrlBox.setBackgroundColor(Color.rgb(31, 31, 36));
        root.addView(setupUrlBox, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(-1, -2);
        actionsParams.topMargin = dp(16);
        root.addView(actions, actionsParams);

        Button connectButton = makeButton("Connect", Color.rgb(10, 132, 255), Color.WHITE);
        actions.addView(connectButton, new LinearLayout.LayoutParams(-1, dp(52)));

        Button scanButton = makeButton("Scan QR for Server URL", Color.rgb(45, 45, 52), Color.WHITE);
        LinearLayout.LayoutParams scanParams = new LinearLayout.LayoutParams(-1, dp(52));
        scanParams.topMargin = dp(10);
        actions.addView(scanButton, scanParams);

        TextView help = label("Turn Web Access ON in desktop Admin tab. Type the URL shown there, or scan its QR if provided. Same Wi-Fi/VPN is required unless you use HTTPS online setup.", 13, Color.rgb(150, 150, 160));
        help.setPadding(0, dp(20), 0, 0);
        root.addView(help, new LinearLayout.LayoutParams(-1, -2));

        View.OnClickListener connectAction = v -> saveAndOpenServer(setupUrlBox.getText().toString());
        connectButton.setOnClickListener(connectAction);
        scanButton.setOnClickListener(v -> startQrScan());
        setupUrlBox.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                connectAction.onClick(connectButton);
                return true;
            }
            return false;
        });

        setContentView(root);
    }

    private void saveAndOpenServer(String rawUrl) {
        String value = normalizeUrl(rawUrl);
        if (value.isEmpty()) {
            Toast.makeText(this, "Enter server URL", Toast.LENGTH_SHORT).show();
            return;
        }
        getPrefs().edit().putString(KEY_SERVER_URL, value).apply();
        serverUrl = value;
        showWebClient(serverUrl);
    }

    private String normalizeUrl(String input) {
        if (input == null) return "";
        String s = input.trim();
        if (s.isEmpty()) return "";
        // Accept QR values like SERVER=http://... or plain URL.
        int eq = s.indexOf('=');
        if (eq >= 0 && s.substring(0, eq).toLowerCase().contains("server")) {
            s = s.substring(eq + 1).trim();
        }
        if (!s.startsWith("http://") && !s.startsWith("https://")) {
            s = "http://" + s;
        }
        while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    private void startQrScan() {
        if (android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, QR_PERMISSION_REQUEST);
            return;
        }
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Scan Ollama Chat server QR");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.initiateScan();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == QR_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) startQrScan();
            else Toast.makeText(this, "Camera permission is needed to scan QR", Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void showWebClient(String url) {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(11, 11, 15));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(11, 11, 15));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);

        CookieManager.getInstance().setAcceptCookie(true);
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request != null && request.isForMainFrame()) {
                    showConnectionError();
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (uri != null && ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    return true;
                } catch (Exception ignored) {
                    return false;
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
                progressBar.setProgress(newProgress);
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                Intent intent;
                try {
                    intent = params != null ? params.createIntent() : new Intent(Intent.ACTION_GET_CONTENT);
                } catch (Exception ex) {
                    intent = new Intent(Intent.ACTION_GET_CONTENT);
                }
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try {
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                } catch (Exception ex) {
                    filePathCallback = null;
                    Toast.makeText(MainActivity.this, "Cannot open file picker", Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }
        });

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);

        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout.LayoutParams pbParams = new FrameLayout.LayoutParams(-1, dp(3));
        pbParams.gravity = Gravity.TOP;
        root.addView(progressBar, pbParams);
        setContentView(root);

        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No network connection", Toast.LENGTH_LONG).show();
        }
        webView.loadUrl(url);
    }

    private void showConnectionError() {
        if (isFinishing()) return;
        new AlertDialog.Builder(this)
                .setTitle("Cannot connect")
                .setMessage("Could not open the Ollama Chat server.\n\nCheck:\n• Web Access is ON in desktop Admin tab\n• Phone is on same Wi-Fi/VPN\n• Server URL is correct\n• Firewall allows the port\n\nCurrent URL:\n" + serverUrl)
                .setPositiveButton("Retry", (d, w) -> { if (webView != null) webView.loadUrl(serverUrl); })
                .setNegativeButton("Change URL", (d, w) -> { getPrefs().edit().remove(KEY_SERVER_URL).apply(); showSetupScreen(); })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult qr = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (qr != null) {
            if (qr.getContents() != null) {
                String value = normalizeUrl(qr.getContents());
                if (setupUrlBox != null) setupUrlBox.setText(value);
                saveAndOpenServer(value);
            }
            return;
        }

        if (requestCode == FILE_CHOOSER_REQUEST) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) result[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(result);
                filePathCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        if (webView != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Ollama Chat")
                    .setItems(new String[]{"Reload", "Change Server URL", "Exit"}, (dialog, which) -> {
                        if (which == 0 && webView != null) webView.reload();
                        if (which == 1) { getPrefs().edit().remove(KEY_SERVER_URL).apply(); showSetupScreen(); }
                        if (which == 2) finish();
                    })
                    .show();
            return;
        }
        super.onBackPressed();
    }

    private boolean isNetworkAvailable() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
            return ni != null && ni.isConnected();
        } catch (Exception ignored) {
            return true;
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
