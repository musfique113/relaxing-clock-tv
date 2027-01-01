package app.relaxingclock.tv;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.webkit.*;
import android.widget.FrameLayout;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Displays the supplied website, with no audio, video, ads, frames or external navigation. */
public final class ClockSurface extends FrameLayout {
    static final String ORIGIN = "https://relaxingclock-com.netlify.app";
    private final WebView web;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SharedPreferences prefs;
    private boolean offline, closed;
    private int shift;
    private final Runnable drift = new Runnable() {
        public void run() {
            if (closed) return;
            int[][] positions = {{0,0},{6,4},{-5,5},{-6,-4},{5,-5}};
            int[] p = positions[(++shift) % positions.length];
            web.animate().translationX(dp(p[0])).translationY(dp(p[1])).setDuration(2500).start();
            handler.postDelayed(this, 60000);
        }
    };
    private final Runnable timeout = () -> { if (!closed && !offline) fallback(); };

    public ClockSurface(Context context) {
        super(context);
        prefs = context.getSharedPreferences("clock", Context.MODE_PRIVATE);
        setBackgroundColor(prefs.getBoolean("pitchBlack",false)?Color.BLACK:Color.rgb(19,19,19));
        web = new WebView(context);
        web.setBackgroundColor(prefs.getBoolean("pitchBlack",false)?Color.BLACK:Color.rgb(19,19,19));
        web.setFocusable(false);
        web.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);
        s.setTextZoom(100);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("appassets.androidplatform.net".equals(u.getHost())) {
                    if (!"/offline.html".equals(u.getPath())) return empty();
                    try { return response("text/html", readAsset("offline.html")); } catch (IOException e) { return empty(); }
                }
                if (!"https".equals(u.getScheme())) return empty();
                String host = u.getHost() == null ? "" : u.getHost();
                String path = u.getPath() == null ? "" : u.getPath();
                if (host.equals("relaxingclock-com.netlify.app")) {
                    if (r.isForMainFrame() && path.equals("/")) {
                        try { return response("text/html", prepare(fetch(ORIGIN + "/"))); }
                        catch (IOException e) { handler.post(() -> fallback()); return empty(); }
                    }
                    // Only static visual assets may leave the app. No media or service worker requests.
                    if (path.matches("(?i).+\\.(css|js|woff2?|ttf|otf|svg|png|jpe?g|webp|gif)$") && !path.contains("service-worker")) return null;
                }
                if ((host.equals("cdnjs.cloudflare.com") || host.equals("unpkg.com")) && path.matches("(?i).+\\.(css|woff2?|ttf|otf)$")) return null;
                return empty();
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (closed) return;
                if (offline) { handler.removeCallbacks(timeout); applyOffline(); return; }
                try {
                    v.evaluateJavascript(readAsset("tv.js"), null);
                    v.evaluateJavascript("!!document.getElementById('big-clock')", value -> {
                        if ("true".equals(value)) handler.removeCallbacks(timeout);
                    });
                } catch (IOException e) { fallback(); }
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame() && !offline) fallback();
            }
        });
        addView(web, new LayoutParams(-1,-1));
        if (prefs.getBoolean("offlineOnly",false)) fallback(); else loadWebsite();
        handler.postDelayed(drift, 60000);
    }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private String readAsset(String name) throws IOException {
        try (InputStream in = getContext().getAssets().open(name)) { return read(in); }
    }
    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(); byte[] buf = new byte[8192]; int n;
        while ((n=in.read(buf))!=-1) { out.write(buf,0,n); if (out.size()>2000000) throw new IOException("Response too large"); }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
    private static String fetch(String url) throws IOException {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(6000); c.setReadTimeout(6000); c.setInstanceFollowRedirects(false);
        try { if (c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode()); try(InputStream in=c.getInputStream()){return read(in);} }
        finally {c.disconnect();}
    }
    private String prepare(String html) {
        String policy="default-src 'none'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline' https://cdnjs.cloudflare.com https://unpkg.com; font-src 'self' data: https://cdnjs.cloudflare.com https://unpkg.com; img-src 'self' data:; connect-src 'none'; media-src 'none'; frame-src 'none'; object-src 'none'; worker-src 'none'; base-uri 'self'";
        String init="<meta http-equiv=\"Content-Security-Policy\" content=\""+policy+"\"><script>"+
            "window.tvPitchBlack="+prefs.getBoolean("pitchBlack",false)+";"+
            "localStorage.setItem('defaultPosition','"+prefs.getInt("style",0)+"');"+
            "localStorage.setItem('defaultClockFormat','"+(prefs.getBoolean("twelve",false)?"12h":"24h")+"');"+
            "localStorage.setItem('hoursColor','"+accent()+"');"+
            "localStorage.setItem('remoteTime','false');localStorage.setItem('blink','false');"+
            "localStorage.setItem('presentation','false');localStorage.setItem('saveEnergy','false');"+
            "localStorage.removeItem('alarmTime');localStorage.removeItem('timerTime');"+
            "</script>";
        return html.replaceFirst("<head>","<head>"+java.util.regex.Matcher.quoteReplacement(init));
    }
    String accent() {
        String[] colors={"#55c4f2","#a7e3c1","#f2bc7b","#c5b0f2","#f1f1f1"};
        return colors[Math.floorMod(prefs.getInt("accent",0),colors.length)];
    }
    private static WebResourceResponse response(String mime,String text) {
        return new WebResourceResponse(mime,"UTF-8",new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }
    private static WebResourceResponse empty(){ return response("text/plain",""); }
    public void loadWebsite() {
        if(closed)return;
        prefs.edit().putBoolean("offlineOnly",false).apply();
        offline=false; handler.removeCallbacks(timeout); handler.postDelayed(timeout,18000);
        web.loadUrl(ORIGIN+"/");
    }
    private void fallback() {
        if(closed || offline)return;
        offline=true; handler.removeCallbacks(timeout); web.stopLoading();
        web.loadUrl("https://appassets.androidplatform.net/offline.html");
    }
    public void useOffline() { prefs.edit().putBoolean("offlineOnly",true).apply(); fallback(); }
    private void applyOffline() {
        web.evaluateJavascript("window.configure("+prefs.getBoolean("twelve",false)+",'"+accent()+"',"+prefs.getInt("style",0)+","+prefs.getBoolean("pitchBlack",false)+");",null);
    }
    public void settingsChanged() {
        int bg=prefs.getBoolean("pitchBlack",false)?Color.BLACK:Color.rgb(19,19,19);
        setBackgroundColor(bg);web.setBackgroundColor(bg);
        if(offline)applyOffline(); else loadWebsite();
    }
    public void pause(){web.onPause();handler.removeCallbacks(drift);}
    public void resume(){web.onResume();handler.removeCallbacks(drift);handler.postDelayed(drift,60000);}
    public void close(){if(closed)return;closed=true;handler.removeCallbacksAndMessages(null);removeView(web);web.stopLoading();web.destroy();}
}
