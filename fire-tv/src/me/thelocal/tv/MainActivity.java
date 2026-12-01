package me.thelocal.tv;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class MainActivity extends Activity {
    private static final String ORIGIN = "https://thelocal.me.uk";
    private static final int BACKGROUND = 0xff111611;
    private static final int GOLD = 0xfff0c577;
    private static final int CREAM = 0xfffff7e7;
    private LinearLayout home;
    private View lastTile;
    private WebView web;
    private String remoteNavigation;
    private boolean errorVisible;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        remoteNavigation = readRemoteNavigation();
        showHome();
    }

    private void showHome() {
        if (home == null) {
            home = column();
            home.setPadding(dp(40), dp(24), dp(40), dp(24));
            home.setGravity(Gravity.CENTER_VERTICAL);
            home.setBackgroundColor(BACKGROUND);

            LinearLayout brand = new LinearLayout(this);
            brand.setGravity(Gravity.CENTER_VERTICAL);
            ImageView logo = new ImageView(this);
            logo.setImageResource(R.drawable.icon);
            brand.addView(logo, new LinearLayout.LayoutParams(dp(52), dp(52)));
            TextView title = label("The Local", 37, GOLD);
            title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            title.setPadding(dp(14), 0, 0, 0);
            brand.addView(title);
            home.addView(brand);

            home.addView(row("Open The Local", "/", "Browse as a guest", "/guest.html"));
            home.addView(row("Football", "/football.html", "Games Room", "/games-room-next.html"));

            TextView hint = label("Use the arrows to move, Select to open and Back to return.", 16, CREAM);
            hint.setPadding(0, dp(18), 0, 0);
            home.addView(hint);
        }
        setContentView(home);
        if (lastTile == null) home.requestFocus();
        else lastTile.requestFocus();
    }

    private LinearLayout row(String left, String leftPath, String right, String rightPath) {
        LinearLayout row = new LinearLayout(this);
        addTile(row, left, leftPath, 0);
        addTile(row, right, rightPath, 12);
        return row;
    }

    private void addTile(LinearLayout row, String text, String path, int margin) {
        Button tile = button(text);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(0, dp(72), 1);
        size.setMargins(dp(margin), dp(12), 0, 0);
        row.addView(tile, size);
        tile.setOnClickListener(view -> {
            lastTile = tile;
            openPage(ORIGIN + path);
        });
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(23);
        button.setFocusable(true);
        button.setTextColor(new ColorStateList(
                new int[][] {new int[] {android.R.attr.state_focused}, new int[0]},
                new int[] {BACKGROUND, CREAM}));
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[] {android.R.attr.state_focused}, tileBackground(GOLD, GOLD));
        states.addState(new int[0], tileBackground(0xff252b23, 0xffa98346));
        button.setBackground(states);
        return button;
    }

    private GradientDrawable tileBackground(int fill, int border) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setStroke(dp(2), border);
        shape.setCornerRadius(dp(12));
        return shape;
    }

    private void openPage(String url) {
        errorVisible = false;
        web = new WebView(this);
        web.setBackgroundColor(BACKGROUND);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return openOutside(Uri.parse(url), true);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return request.isForMainFrame() && openOutside(request.getUrl(), request.hasGesture());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!errorVisible && isLocal(Uri.parse(url))) {
                    view.evaluateJavascript(remoteNavigation, null);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showError(request.getUrl().toString());
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse response) {
                if (request.isForMainFrame()) showError(request.getUrl().toString());
            }

            @Override
            public void onReceivedError(WebView view, int code, String message, String url) {
                if (android.os.Build.VERSION.SDK_INT < 23) showError(url);
            }
        });
        setContentView(web);
        web.requestFocus();
        web.loadUrl(url);
    }

    private boolean isLocal(Uri url) {
        return "https".equals(url.getScheme()) && "thelocal.me.uk".equalsIgnoreCase(url.getHost())
                && (url.getPort() == -1 || url.getPort() == 443);
    }

    private boolean openOutside(Uri url, boolean userInitiated) {
        if (isLocal(url)) return false;
        if (userInitiated && "https".equals(url.getScheme())) {
            Intent browser = new Intent(Intent.ACTION_VIEW, url);
            browser.addCategory(Intent.CATEGORY_BROWSABLE);
            try {
                startActivity(browser);
            } catch (ActivityNotFoundException unavailable) {
                Toast.makeText(this, "Install a browser to open this link.", Toast.LENGTH_LONG).show();
            }
        }
        return true;
    }

    private void showError(String url) {
        if (errorVisible) return;
        errorVisible = true;
        LinearLayout panel = column();
        panel.setBackgroundColor(BACKGROUND);
        panel.setGravity(Gravity.CENTER);
        panel.addView(label("The Local couldn’t load this page", 28, GOLD));
        panel.addView(label("Check your internet connection and try again.", 18, CREAM));
        Button retry = button("Try again");
        panel.addView(retry, new LinearLayout.LayoutParams(dp(240), dp(64)));
        retry.setOnClickListener(view -> {
            releaseWeb();
            openPage(isLocal(Uri.parse(url)) ? url : ORIGIN);
        });
        setContentView(panel);
        retry.requestFocus();
    }

    private String readRemoteNavigation() {
        try (InputStream input = getAssets().open("remote.js");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toString("UTF-8");
        } catch (IOException unavailable) {
            return "";
        }
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private TextView label(String text, int size, int color) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextSize(size);
        label.setTextColor(color);
        return label;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        if (web == null) {
            super.onBackPressed();
        } else if (!errorVisible && web.canGoBack()) {
            web.goBack();
        } else {
            showHome();
            releaseWeb();
        }
    }

    private void releaseWeb() {
        if (web == null) return;
        if (web.getParent() instanceof android.view.ViewGroup) {
            ((android.view.ViewGroup) web.getParent()).removeView(web);
        }
        web.stopLoading();
        web.destroy();
        web = null;
    }

    @Override
    protected void onDestroy() {
        releaseWeb();
        super.onDestroy();
    }
}
