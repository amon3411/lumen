package com.amon3411.lumen;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Environment;
import android.content.Context;
import android.app.DownloadManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.List;
import android.view.WindowManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.view.HapticFeedbackConstants;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class MainActivity extends Activity {
    private WebView web;
    private boolean pageReady = false;
    private String sharedText = null;
    private String pairUrl = null;
    private String pairToken = null;
    private boolean listening = false;
    private PermissionRequest pendingCam = null;
    private PermissionRequest pendingAudio = null;
    private ValueCallback<Uri[]> filePathCallback = null;
    private boolean notifPermissionRequested = false;

    // Cache for the encrypted AES key (generated once per app launch)
    private SecretKey secretKeyCache = null;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 10) {
            if (filePathCallback == null) return;
            Uri[] result = null;
            if (resultCode == Activity.RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int count = data.getClipData().getItemCount();
                    result = new Uri[count];
                    for (int i = 0; i < count; i++) result[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
            }
            filePathCallback.onReceiveValue(result);
            filePathCallback = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        boolean camOk = checkSelfPermission("android.permission.CAMERA") == PackageManager.PERMISSION_GRANTED;
        boolean audOk = checkSelfPermission("android.permission.RECORD_AUDIO") == PackageManager.PERMISSION_GRANTED;
        if (code == 7) {
            PermissionRequest r = pendingCam != null ? pendingCam : pendingAudio;
            java.util.ArrayList<String> grant = new java.util.ArrayList<String>();
            if (camOk) grant.add(PermissionRequest.RESOURCE_VIDEO_CAPTURE);
            if (audOk) grant.add(PermissionRequest.RESOURCE_AUDIO_CAPTURE);
            if (r != null) {
                if (!grant.isEmpty()) r.grant(grant.toArray(new String[0])); else r.deny();
            }
            pendingCam = null; pendingAudio = null;
            return;
        }
        if (code == 8 && pendingCam != null) {
            if (camOk) pendingCam.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});
            else pendingCam.deny();
            pendingCam = null;
        }
        if (code == 9 && pendingAudio != null) {
            if (audOk) pendingAudio.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
            else pendingAudio.deny();
            pendingAudio = null;
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#131316"));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        // Lets the bundled page call Home Assistant on the home network
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String url) {
                pageReady = true;
                deliverShared();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("file".equals(u.getScheme())) return false;
                try {
                    if ("intent".equals(u.getScheme())) {
                        Intent i = Intent.parseUri(u.toString(), Intent.URI_INTENT_SCHEME);
                        try { startActivity(i); }
                        catch (Exception e) {
                            String fb = i.getStringExtra("browser_fallback_url");
                            if (fb != null) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(fb)));
                        }
                    } else startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) {}
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(() -> {
                    boolean cam = false, aud = false;
                    for (String x : r.getResources()) {
                        if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(x)) cam = true;
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(x)) aud = true;
                    }
                    if (!cam && !aud) { r.deny(); return; }
                    if (Build.VERSION.SDK_INT >= 23) {
                        boolean needCam = cam && checkSelfPermission("android.permission.CAMERA") != PackageManager.PERMISSION_GRANTED;
                        boolean needAud = aud && checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED;
                        if (needCam || needAud) {
                            if (needCam) pendingCam = r; else pendingCam = null;
                            if (needAud) pendingAudio = r; else pendingAudio = null;
                            if (needCam && needAud) {
                                requestPermissions(new String[]{"android.permission.CAMERA", "android.permission.RECORD_AUDIO"}, 7);
                            } else if (needCam) {
                                requestPermissions(new String[]{"android.permission.CAMERA"}, 8);
                            } else {
                                requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 9);
                            }
                            return;
                        }
                    }
                    java.util.ArrayList<String> grant = new java.util.ArrayList<String>();
                    if (cam) grant.add(PermissionRequest.RESOURCE_VIDEO_CAPTURE);
                    if (aud) grant.add(PermissionRequest.RESOURCE_AUDIO_CAPTURE);
                    r.grant(grant.toArray(new String[0]));
                });
            }

            @Override
            public void onPermissionRequestCanceled(PermissionRequest r) {
                if (r == pendingCam) pendingCam = null;
                if (r == pendingAudio) pendingAudio = null;
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) filePathCallback.onReceiveValue(null);
                filePathCallback = callback;
                try {
                    Intent intent = params != null ? params.createIntent() : new Intent(Intent.ACTION_GET_CONTENT);
                    if (intent == null) intent = new Intent(Intent.ACTION_GET_CONTENT);
                    if (intent.getAction() == null) intent.setAction(Intent.ACTION_GET_CONTENT);
                    if (intent.getType() == null) intent.setType("*/*");
                    startActivityForResult(Intent.createChooser(intent, "Choose file"), 10);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Native(), "VestaNative");
        // Android 15+ draws apps edge-to-edge; keep Vesta clear of the status bar,
        // gesture bar and keyboard by padding a container with the system insets.
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#131316"));
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                android.graphics.Insets b = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(b.left, b.top, b.right, b.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);
        takeShared(getIntent());
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/lumen.html");
    }

    /** Small bridge so the page can open other apps (like a router or speaker app). */
    class Native {
        @JavascriptInterface
        public boolean openApp(String pkg) {
            PackageManager pm = getPackageManager();
            Intent i = pm.getLaunchIntentForPackage(pkg);
            if (i == null) {
                Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg);
                List<ResolveInfo> l = pm.queryIntentActivities(q, 0);
                if (!l.isEmpty()) {
                    ActivityInfo ai = l.get(0).activityInfo;
                    i = new Intent(q).setClassName(ai.packageName, ai.name);
                }
            }
            if (i == null) return false;
            final Intent go = i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            runOnUiThread(() -> { try { startActivity(go); } catch (Exception ignored) {} });
            return true;
        }

        /** Saves a (signed) http(s) link to the phone's Downloads/MiCasa folder with a notification. */
        @JavascriptInterface
        public boolean download(String url, String name) {
            if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return false;
            final String safe = (name == null || name.isEmpty() ? "micasa-download" : name).replaceAll("[^A-Za-z0-9._-]", "_");
            runOnUiThread(() -> {
                try {
                    DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
                    r.setTitle(safe);
                    r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "MiCasa/" + safe);
                    ((DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(r);
                } catch (Exception ignored) {}
            });
            return true;
        }

        /** Opens Android's "Cast screen" picker so the phone can mirror to the TV. */
        @JavascriptInterface
        public boolean openCast() {
            String[] actions = {Settings.ACTION_CAST_SETTINGS, "android.settings.WIFI_DISPLAY_SETTINGS"};
            for (String a : actions) {
                try {
                    Intent i = new Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    if (i.resolveActivity(getPackageManager()) != null) { runOnUiThread(() -> startActivity(i)); return true; }
                } catch (Exception ignored) {}
            }
            return false;
        }

        /** Secrets (the Home Assistant token) are encrypted with a key kept in Android's hardware key store. */
        @JavascriptInterface
        public String getSecret(String name) {
            try {
                String v = prefs().getString(name, null);
                if (v == null) return "";
                byte[] all = Base64.decode(v, Base64.NO_WRAP);
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(128, all, 0, 12));
                return new String(c.doFinal(all, 12, all.length - 12), StandardCharsets.UTF_8);
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public boolean setSecret(String name, String value) {
            try {
                SharedPreferences.Editor ed = prefs().edit();
                if (value == null || value.isEmpty()) {
                    ed.remove(name).apply();
                    return true;
                }
                Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
                c.init(Cipher.ENCRYPT_MODE, secretKey());
                byte[] iv = c.getIV();
                byte[] ct = c.doFinal(value.getBytes(StandardCharsets.UTF_8));
                if (iv.length != 12) return false;
                byte[] all = new byte[iv.length + ct.length];
                System.arraycopy(iv, 0, all, 0, iv.length);
                System.arraycopy(ct, 0, all, iv.length, ct.length);
                ed.putString(name, Base64.encodeToString(all, Base64.NO_WRAP)).apply();
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** Pops a high-priority phone notification (used by the cry/scream alert). */
        @JavascriptInterface
        public boolean notify(String title, String text) {
            try {
                NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                if (Build.VERSION.SDK_INT >= 33 && !notifPermissionRequested && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    notifPermissionRequested = true;
                    runOnUiThread(() -> requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7));
                }
                if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel("alerts") == null) {
                    NotificationChannel ch = new NotificationChannel("alerts", "Camera alerts", NotificationManager.IMPORTANCE_HIGH);
                    ch.setDescription("Crying or screaming heard on a camera");
                    ch.enableVibration(true);
                    ch.setVibrationPattern(new long[]{0, 400, 200, 400, 200, 400});
                    nm.createNotificationChannel(ch);
                }
                Intent open = new Intent(MainActivity.this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                PendingIntent pi = PendingIntent.getActivity(MainActivity.this, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(MainActivity.this, "alerts") : new Notification.Builder(MainActivity.this);
                b.setSmallIcon(getApplicationInfo().icon).setContentTitle(title).setContentText(text)
                        .setAutoCancel(true).setContentIntent(pi).setCategory(Notification.CATEGORY_ALARM);
                if (Build.VERSION.SDK_INT < 26) b.setPriority(Notification.PRIORITY_MAX).setVibrate(new long[]{0, 400, 200, 400});
                nm.notify((int) (System.currentTimeMillis() % 100000), b.build());
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** Keeps the screen on (and keeps listening when the app is in the background) during a cry alert. */
        @JavascriptInterface
        public void keepAwake(boolean on) {
            listening = on;
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
            if (on && Build.VERSION.SDK_INT >= 33 && !notifPermissionRequested && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                notifPermissionRequested = true;
                runOnUiThread(() -> requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7));
            }
        }

        /** Full-screen camera view: hide the status/navigation bars and turn sideways (or back). */
        @JavascriptInterface
        public void immersive(boolean on, boolean landscape) {
            runOnUiThread(() -> {
                setRequestedOrientation(!on ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        : landscape ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
                if (Build.VERSION.SDK_INT >= 30) {
                    android.view.WindowInsetsController c = getWindow().getInsetsController();
                    if (c != null) {
                        if (on) {
                            c.hide(WindowInsets.Type.systemBars());
                            c.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                        } else c.show(WindowInsets.Type.systemBars());
                    }
                } else {
                    getWindow().getDecorView().setSystemUiVisibility(on
                            ? android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | android.view.View.SYSTEM_UI_FLAG_FULLSCREEN | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            : 0);
                }
            });
        }

        @JavascriptInterface
        public void buzz() {
            runOnUiThread(() -> web.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP));
        }

        @JavascriptInterface
        public boolean hasMic() {
            return Build.VERSION.SDK_INT < 23 || checkSelfPermission("android.permission.RECORD_AUDIO") == PackageManager.PERMISSION_GRANTED;
        }

        @JavascriptInterface
        public void requestMic() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 11);
                }
            });
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("vesta_secure", MODE_PRIVATE);
    }

    private SecretKey secretKey() throws Exception {
        // Return cached key if available
        if (secretKeyCache != null) return secretKeyCache;

        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (!ks.containsAlias("vesta_token_key")) {
            KeyGenerator g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            g.init(new KeyGenParameterSpec.Builder("vesta_token_key",
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build());
            secretKeyCache = g.generateKey();
            return secretKeyCache;
        }
        secretKeyCache = ((KeyStore.SecretKeyEntry) ks.getEntry("vesta_token_key", null)).getSecretKey();
        return secretKeyCache;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        takeShared(intent);
        deliverShared();
    }

    private void takeShared(Intent i) {
        if (i == null) return;
        if (Intent.ACTION_SEND.equals(i.getAction()) && "text/plain".equals(i.getType())) {
            sharedText = i.getStringExtra(Intent.EXTRA_TEXT);
        } else if (Intent.ACTION_VIEW.equals(i.getAction()) && i.getData() != null) {
            // micasa://connect?url=...&token=... (also accepts legacy vesta://connect) - connection details from a scanned QR code
            Uri u = i.getData();
            String scheme = u.getScheme();
            if (("micasa".equalsIgnoreCase(scheme) || "vesta".equalsIgnoreCase(scheme)) && "connect".equalsIgnoreCase(u.getHost())) {
                String uUrl = u.getQueryParameter("url");
                String uTok = u.getQueryParameter("token");
                if (uUrl != null) uUrl = uUrl.trim();
                if (uTok != null) uTok = uTok.trim();
                if (uUrl != null && (uUrl.regionMatches(true, 0, "http://", 0, 7)
                        || uUrl.regionMatches(true, 0, "https://", 0, 8))) {
                    pairUrl = uUrl;
                    pairToken = uTok == null ? "" : uTok;
                }
            }
        }
    }

    private void deliverShared() {
        if (!pageReady) return;
        if (pairUrl != null || pairToken != null) {
            String url = pairUrl;
            String token = pairToken;
            pairUrl = null;
            pairToken = null;
            if (url != null && token != null) {
                // The page asks the user to confirm before saving anything.
                String js = "setTimeout(function(){window.vestaPair&&vestaPair("
                        + org.json.JSONObject.quote(url) + "," + org.json.JSONObject.quote(token) + ")},1500)";
                web.evaluateJavascript(js, null);
            }
        }
        if (sharedText == null) return;
        String js = "setTimeout(function(){window.vestaShared&&vestaShared(" + org.json.JSONObject.quote(sharedText) + ")},1500)";
        sharedText = null;
        web.evaluateJavascript(js, null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (!listening) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        // Pull fresh state from Home Assistant every time the app comes back
        web.evaluateJavascript("window.lumenResync && lumenResync()", null);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        // Let Lumen close an open panel first; otherwise leave the app
        web.evaluateJavascript("window.lumenBack ? lumenBack() : false", r -> {
            if ("true".equals(r)) return;
            if (web.canGoBack()) web.goBack();
            else finish();
        });
    }
}
