package com.lovo.webviewcheck;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.webkit.Profile;
import androidx.webkit.ProfileStore;
import androidx.webkit.WebViewFeature;
import java.util.List;

public class MainActivity extends Activity {
    private TextView output;
    private void log(String s) { output.append(s + "\n"); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 28, 28, 28);
        scroll.addView(layout);
        output = new TextView(this);
        output.setTextSize(16);
        Button check = new Button(this);
        check.setText("重新检测");
        Button isolate = new Button(this);
        isolate.setText("创建 A/B 并测试 Cookie 隔离");
        layout.addView(check);
        layout.addView(isolate);
        layout.addView(output);
        setContentView(scroll);

        String provider = "未知";
        if (WebView.getCurrentWebViewPackage() != null) {
            provider = WebView.getCurrentWebViewPackage().getPackageName()
                + " / " + WebView.getCurrentWebViewPackage().versionName;
        }
        log("当前 WebView：" + provider);
        log("Android API：" + android.os.Build.VERSION.SDK_INT);
        checkFeature();
        check.setOnClickListener(v -> checkFeature());
        isolate.setOnClickListener(v -> runIsolationTest());
    }

    private boolean isSupported() {
        return WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE);
    }

    private void checkFeature() {
        try {
            boolean supported = isSupported();
            log("MULTI_PROFILE：" + (supported ? "支持 ✓" : "不支持 ✗"));
            if (supported) {
                List<String> names = ProfileStore.getInstance().getAllProfileNames();
                log("ProfileStore：可调用 ✓");
                log("当前 Profile 数量（含默认 Profile）：" + names.size());
            } else {
                log("当前 WebView 未报告 MULTI_PROFILE 支持。");
            }
        } catch (Throwable e) {
            log("检测异常：" + e.getClass().getSimpleName() + "：" + e.getMessage());
        }
    }

    private void runIsolationTest() {
        if (!isSupported()) {
            log("未执行：当前 WebView 不支持 MULTI_PROFILE。");
            return;
        }
        try {
            ProfileStore store = ProfileStore.getInstance();
            Profile a = store.getOrCreateProfile("lovo_test_A");
            Profile b = store.getOrCreateProfile("lovo_test_B");
            String url = "https://example.com";
            a.getCookieManager().setCookie(url, "mp_test=from_A; Path=/");
            b.getCookieManager().setCookie(url, "mp_test=from_B; Path=/");
            a.getCookieManager().flush();
            b.getCookieManager().flush();
            String ca = a.getCookieManager().getCookie(url);
            String cb = b.getCookieManager().getCookie(url);
            boolean pass = ca != null && cb != null
                && ca.contains("from_A") && !ca.contains("from_B")
                && cb.contains("from_B") && !cb.contains("from_A");
            log("A Cookie：" + ca);
            log("B Cookie：" + cb);
            log("Cookie 隔离：" + (pass ? "通过 ✓" : "未通过 ✗"));
            log("测试 Profile：lovo_test_A / lovo_test_B");
            log("说明：本测试只写入 example.com 的测试 Cookie，不登录任何账号。");
        } catch (Throwable e) {
            log("隔离测试异常：" + e.getClass().getSimpleName() + "：" + e.getMessage());
        }
    }
}
