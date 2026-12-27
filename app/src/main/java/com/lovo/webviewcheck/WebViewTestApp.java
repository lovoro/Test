package com.lovo.webviewcheck;

import android.app.Application;
import android.os.Build;
import android.webkit.WebView;

public class WebViewTestApp extends Application {
    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 28) {
            String process = Application.getProcessName();
            if (process != null && process.endsWith(":profileA")) {
                WebView.setDataDirectorySuffix("profile_a");
            } else if (process != null && process.endsWith(":profileB")) {
                WebView.setDataDirectorySuffix("profile_b");
            }
        }
    }
}