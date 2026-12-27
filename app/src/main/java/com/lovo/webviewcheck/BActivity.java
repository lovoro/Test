package com.lovo.webviewcheck;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class BActivity extends Activity {
    private TextView output;
    private void log(String s) { output.append(s + "\n"); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 28, 28, 28);
        output = new TextView(this);
        output.setTextSize(16);
        Button write = new Button(this);
        write.setText("在 B 进程写入 Cookie");
        Button read = new Button(this);
        read.setText("读取 B 进程 Cookie");
        layout.addView(write);
        layout.addView(read);
        layout.addView(output);
        setContentView(layout);

        log("当前进程：" + android.app.Application.getProcessName());
        log("当前 WebView：" + provider());
        log("数据目录后缀：profile_b");
        write.setOnClickListener(v -> writeCookie());
        read.setOnClickListener(v -> readCookie());
    }

    private String provider() {
        try {
            android.content.pm.PackageInfo p = WebView.getCurrentWebViewPackage();
            return p == null ? "未知" : p.packageName + " / " + p.versionName;
        } catch (Throwable e) { return "读取失败：" + e; }
    }

    private void writeCookie() {
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.setCookie("https://example.com", "mp_process_test=from_B; Path=/; Secure");
            cm.flush();
            log("B 写入完成：mp_process_test=from_B");
        } catch (Throwable e) { log("B 写入失败：" + e); }
    }

    private void readCookie() {
        try {
            String c = CookieManager.getInstance().getCookie("https://example.com");
            log("B 读取结果：" + c);
            log(c != null && c.contains("from_B") && !c.contains("from_A")
                ? "B 进程 Cookie 检查：符合预期 ✓" : "B 进程 Cookie 检查：请结合 A 结果判断");
        } catch (Throwable e) { log("读取失败：" + e); }
    }
}