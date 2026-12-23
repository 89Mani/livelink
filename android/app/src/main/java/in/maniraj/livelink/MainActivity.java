package in.maniraj.livelink;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Opens the phone screen served by the laptop. New buttons need no new APK. */
public class MainActivity extends Activity {
    private static final String PREFS = "livelink";
    private static final String LINK = "link";

    private WebView web;
    private LinearLayout connect;
    private TextView message;
    private EditText input;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setUserAgentString(s.getUserAgentString() + " LiveLinkApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !isLaptopLink(r.getUrl());
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) offline();
            }

            @Override
            public void onReceivedHttpError(WebView v, WebResourceRequest r, WebResourceResponse e) {
                if (r.isForMainFrame()) offline();
            }
        });
        root.addView(web);
        buildConnectScreen();
        root.addView(connect);
        setContentView(root);

        if (!openFrom(getIntent())) {
            String last = getSharedPreferences(PREFS, MODE_PRIVATE).getString(LINK, "");
            if (last.isEmpty()) showConnect("Scan the QR code on the laptop website with your phone camera, then tap Open in LiveLink app.");
            else load(last);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        openFrom(intent);
    }

    private boolean openFrom(Intent intent) {
        Uri d = intent == null ? null : intent.getData();
        if (d == null || !"livelink".equals(d.getScheme()) || d.isOpaque()) return false;
        String u = d.getQueryParameter("u");
        if (u == null || !isLaptopLink(Uri.parse(u))) return false;
        load(u);
        return true;
    }

    /** Only the laptop's tunnel address may open inside the app. */
    private static boolean isLaptopLink(Uri u) {
        return "https".equals(u.getScheme()) && u.getHost() != null
                && u.getHost().endsWith(".trycloudflare.com") && "/phone".equals(u.getPath());
    }

    private void load(String link) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(LINK, link).apply();
        connect.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        web.loadUrl(link);
    }

    private void offline() {
        showConnect("Server offline. Start LiveLink on the laptop, then scan the new QR code.");
    }

    private void showConnect(String text) {
        message.setText(text);
        web.setVisibility(View.GONE);
        connect.setVisibility(View.VISIBLE);
    }

    private void buildConnectScreen() {
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        connect = new LinearLayout(this);
        connect.setOrientation(LinearLayout.VERTICAL);
        connect.setGravity(Gravity.CENTER_VERTICAL);
        connect.setPadding(pad, pad, pad, pad);
        connect.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("LiveLink");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(20, 39, 45));
        message = new TextView(this);
        message.setTextSize(17);
        message.setTextColor(Color.rgb(20, 39, 45));
        message.setPadding(0, pad / 2, 0, pad);
        input = new EditText(this);
        input.setHint("Or paste the phone link here");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        Button go = new Button(this);
        go.setText("Connect");
        go.setOnClickListener(v -> {
            String u = input.getText().toString().trim();
            if (isLaptopLink(Uri.parse(u))) load(u);
            else input.setError("Paste the full link from the laptop website");
        });
        Button again = new Button(this);
        again.setText("Try last laptop again");
        again.setOnClickListener(v -> {
            String last = getSharedPreferences(PREFS, MODE_PRIVATE).getString(LINK, "");
            if (!last.isEmpty()) load(last);
        });
        connect.addView(title);
        connect.addView(message);
        connect.addView(input);
        connect.addView(go);
        connect.addView(again);
        connect.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
