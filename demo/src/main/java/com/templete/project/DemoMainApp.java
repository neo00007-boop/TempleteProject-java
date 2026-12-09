package com.templete.project;

import android.annotation.SuppressLint;
import android.content.Context;

import com.lib.base.config.App;
import com.lib.network.HttpConfig;
import com.templete.project.http.ApiResultSampleInterceptor;

import androidx.annotation.NonNull;
import androidx.multidex.MultiDex;

/**
 * @author xwchen
 * Date         2021/10/11.
 */
public class DemoMainApp extends App {
    public static final String TAG = "MainApp";
    @SuppressLint("StaticFieldLeak")
    private static DemoMainApp mainApp;

    /**
     * 冷启时先出启动图，再做路由和数据库。其它入口仍在页面创建时补上。
     */
    @Override
    protected boolean postponeHeavyInit() {
        return true;
    }

    @Override
    public void onCreate() {
        mainApp = this;
        super.onCreate();
        // 如果不用百分比布局这一套，可以使用修改density的方案（二选一不要同时使用）
        // 参考375设计稿，直接使用测量值的dp，sp
        // ScreenAdapter.init(this, 375f);
    }

    @Override
    protected void onConfigNetwork(@NonNull HttpConfig.Builder builder) {
        builder.interceptor(new ApiResultSampleInterceptor());
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    public static DemoMainApp getMainApp() {
        return mainApp;
    }

}
