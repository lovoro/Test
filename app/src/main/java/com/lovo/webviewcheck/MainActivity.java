package com.lovo.webviewcheck;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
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
        write.setText("① 在 A 进程写入 Cookie");
        Button read = new Button(this);
        read.setText("③ 返回 A，读取 Cookie");
        Button openB = new Button(this);
        openB.setText("② 打开 B 进程测试");
        layout.addView(write);
        layout.addView(openB);
        layout.addView(read);
        layout.addView(output);
        setContentView(layout);

        log("方案：Android WebView 独立进程 + 独立数据目录");
        log("当前进程：" + android.app.Application.getProcessName());
        log("当前 WebView：" + provider());
        log("数据目录后缀：profile_a");
        log("Android API：" + android.os.Build.VERSION.SDK_INT);
        write.setOnClickListener(v -> writeCookie("from_A"));
        read.setOnClickListener(v -> readCookie("A"));
        openB.setOnClickListener(v -> startActivity(new Intent(this, BActivity.class)));
    }

    private String provider() {
        try {
            android.content.pm.PackageInfo p = WebView.getCurrentWebViewPackage();
            return p == null ? "未知" : p.packageName + " / " + p.versionName;
        } catch (Throwable e) { return "读取失败：" + e; }
    }

    private void writeCookie(String value) {
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.setCookie("https://example.com", "mp_process_test=" + value + "; Path=/; Secure");
            cm.flush();
            log("A 写入完成：mp_process_test=" + value);
        } catch (Throwable e) { log("A 写入失败：" + e); }
    }

    private void readCookie(String label) {
        try {
            String c = CookieManager.getInstance().getCookie("https://example.com");
            log(label + " 读取结果：" + c);
            log(c != null && c.contains("from_A") && !c.contains("from_B")
                ? "A 进程 Cookie 检查：符合预期 ✓" : "A 进程 Cookie 检查：请结合 B 结果判断");
        } catch (Throwable e) { log("读取失败：" + e); }
    }
}