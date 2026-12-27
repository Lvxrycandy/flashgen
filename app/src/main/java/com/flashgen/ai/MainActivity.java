package com.flashgen.ai;

import android.app.Activity;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);

        web.setDownloadListener((url, ua, disposition, mime, length) -> saveImage(url));

        // An https base URL gives the page a secure context (clipboard, storage).
        try (InputStream in = getAssets().open("index.html");
             Scanner sc = new Scanner(in, StandardCharsets.UTF_8.name())) {
            String html = sc.useDelimiter("\\A").next();
            web.loadDataWithBaseURL("https://flashgen.invalid/", html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            Toast.makeText(this, "Could not load app", Toast.LENGTH_LONG).show();
        }
    }

    private void saveImage(String url) {
        if (!url.startsWith("data:image/")) return;
        try {
            int comma = url.indexOf(',');
            String mime = url.substring(5, url.indexOf(';'));
            byte[] bytes = Base64.decode(url.substring(comma + 1), Base64.DEFAULT);
            String ext = mime.equals("image/jpeg") ? ".jpg" : mime.equals("image/webp") ? ".webp" : ".png";

            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, "flashgen-" + System.currentTimeMillis() + ext);
            v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                out.write(bytes);
            }
            Toast.makeText(this, "Saved to Downloads", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Download failed", Toast.LENGTH_SHORT).show();
        }
    }
}
