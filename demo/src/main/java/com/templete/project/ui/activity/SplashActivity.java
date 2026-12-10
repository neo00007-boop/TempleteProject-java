package com.templete.project.ui.activity;

/**
 * Desc: 旧红底启动页，主题在清单里固定为 AppTheme.BG，展示整图后进入首页。
 * Author: xwchen
 * Created On: 2026/12/9 14:08
 */

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    /** 整图露出后的最短停留，避免一闪而过。 */
    private static final long SPLASH_HOLD_MS = 2000L;

    /** 是否已开始跳转首页，防止 exit / 超时重复触发。 */
    private boolean navigated;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 不 setContentView，主题 windowBackground 就是整图
        applySplashWindow();
        Choreographer.getInstance().postFrameCallback(frameTimeNanos -> goMainAfterInit());
    }

    /**
     * 全屏沉浸，避免和主题启动图错位。
     */
    private void applySplashWindow() {
        overridePendingTransition(0, 0);
        getWindow().setWindowAnimations(0);
        int visibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && lightStatusBar()) {
            // 浅色底主题才保持深色图标；红底旧图不设，避免白字被改成黑字
            visibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(visibility);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            getWindow().setNavigationBarContrastEnforced(false);
        }
    }

    /**
     * 当前主题是否要求浅色状态栏（深色图标）。红底旧启动图为 false。
     */
    private boolean lightStatusBar() {
        TypedValue value = new TypedValue();
        if (!getTheme().resolveAttribute(android.R.attr.windowLightStatusBar, value, true)) {
            return false;
        }
        return value.type == TypedValue.TYPE_INT_BOOLEAN && value.data != 0;
    }

    /**
     * 首帧之后停留再进首页。
     */
    private void goMainAfterInit() {
        if (navigated || isFinishing()) {
            return;
        }
        navigated = true;
        getWindow().getDecorView().postDelayed(this::openMainAndFinish, SPLASH_HOLD_MS);
    }

    /**
     * 无动画进入首页，启动页自行 finish，首页不再叠启动图。
     */
    private void openMainAndFinish() {
        if (isFinishing()) {
            return;
        }
        Intent intent = new Intent(this, MainTemplateActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
        overridePendingTransition(0, 0);
    }
}
