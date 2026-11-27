package org.leonidafan.guidefa;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final String HOME = "https://" + HOST + "/index.html";
    private static final String CSP = "default-src 'none'; script-src 'unsafe-inline'; "
        + "style-src 'unsafe-inline'; img-src 'self'; base-uri 'none'; form-action 'none'";
    private static final int BACKGROUND = 0xff100d1e;
    private WebView page;

    private static boolean secure(Uri uri) {
        return "https".equals(uri.getScheme()) && uri.getUserInfo() == null && uri.getPort() == -1;
    }

    private static boolean local(Uri uri) {
        return secure(uri) && HOST.equals(uri.getHost()) && uri.getQuery() == null;
    }

    private boolean navigate(Uri uri, boolean mainFrame, boolean userGesture) {
        if (local(uri) && "/index.html".equals(uri.getEncodedPath())) return false;
        final String host = uri.getHost();
        if (mainFrame && userGesture && secure(uri) && ("www.ign.com".equals(host)
                || "www.rockstargames.com".equals(host) || "www.redbull.com".equals(host))) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, "برای باز کردن این لینک، یک مرورگر لازم است.", Toast.LENGTH_SHORT).show();
            }
        }
        return true;
    }

    private WebResourceResponse serve(WebResourceRequest req) {
        Uri uri = req.getUrl();
        String path = uri.getEncodedPath();
        if ("GET".equals(req.getMethod()) && local(uri) && path != null) {
            boolean isHtml = "/index.html".equals(path) && req.isForMainFrame();
            boolean isImage = !req.isForMainFrame()
                && path.matches("/media/(cover|keys|gellhorn|neon|marina)\\.webp");
            if (isHtml || isImage) {
                try {
                    return new WebResourceResponse(isHtml ? "text/html" : "image/webp",
                        isHtml ? "UTF-8" : null, 200, "OK",
                        isHtml ? Collections.singletonMap("Content-Security-Policy", CSP) : Collections.emptyMap(),
                        getAssets().open(path.substring(1)));
                } catch (IOException ignored) { /* Return a local 404 below. */ }
            }
        }
        return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
            Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BACKGROUND);
        setContentView(root);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets padding = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                    view.setPadding(padding.left, padding.top, padding.right, padding.bottom);
                }
                return insets;
            }
        });
        page = new WebView(this);
        page.setBackgroundColor(BACKGROUND);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
        WebSettings settings = page.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        page.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return navigate(request.getUrl(), request.isForMainFrame(), request.hasGesture());
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return serve(request);
            }
        });
        if (state == null || page.restoreState(state) == null) page.loadUrl(HOME);
        root.requestApplyInsets();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        page.saveState(out);
    }

    @Override public void onBackPressed() {
        if (page.canGoBack()) page.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (page != null) {
            ((FrameLayout) page.getParent()).removeView(page);
            page.destroy();
            page = null;
        }
        super.onDestroy();
    }
}
