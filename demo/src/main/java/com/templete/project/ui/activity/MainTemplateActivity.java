package com.templete.project.ui.activity;

import android.content.ComponentCallbacks;
import android.content.res.Configuration;
import android.util.DisplayMetrics;

import androidx.annotation.NonNull;

import com.alibaba.android.arouter.facade.annotation.Route;
import com.greendao.db.helper.CityBeanDao;
import com.greendao.db.util.LocalRepository;
import com.lib.base.ui.activity.BaseMvvmActivity;
import com.lib.base.ui.activity.TitleBarTheme;
import com.lib.router.RoutePath;
import com.lib.base.util.LoginUtil;
import com.templete.project.R;
import com.templete.project.databinding.MainTempleteActivityBinding;
import com.templete.project.mvvm.MainViewModel;
import com.templete.project.ui.fragment.FifthFragment;
import com.templete.project.ui.fragment.FirstFragment;
import com.templete.project.ui.fragment.ForthFragment;
import com.templete.project.ui.fragment.SecondFragment;
import com.templete.project.ui.fragment.ThirdFragment;
import com.templete.project.ui.widget.TabHost;

/**
 * @author xwchen
 */
@Route(path = RoutePath.DEMO_MAIN)
public class MainTemplateActivity extends BaseMvvmActivity<MainTempleteActivityBinding, MainViewModel> {
    public static final String TAG = "MainActivity";

    /**
     * 上次用过的短边像素。折叠内外屏切换后，已 inflate 的 @dimen/w_*（px）不会自动重算，
     * 短边变化时 recreate，重新匹配 values-{H}x{W}。
     */
    private static int sLastShortSide;

    /** 应用级配置回调：部分机型切外屏不一定走 Activity.onConfigurationChanged。 */
    private final ComponentCallbacks screenSizeCallbacks = new ComponentCallbacks() {
        @Override
        public void onConfigurationChanged(@NonNull Configuration newConfig) {
            recreateIfShortSideChanged();
        }

        @Override
        public void onLowMemory() {
        }
    };

    @Override
    protected Class<MainViewModel> getViewModelClass() {
        return MainViewModel.class;
    }

    @Override
    public int getTitleTheme() {
        return TitleBarTheme.THEME_NONE;
    }

    @Override
    public boolean darkStatusBarFont() {
        return true;
    }

    @Override
    protected MainTempleteActivityBinding viewBinding() {
        return MainTempleteActivityBinding.inflate(getLayoutInflater());
    }

    @Override
    public int finishAnimType() {
        return ANIM_NO;
    }

    @Override
    public void inits() {
        //使用正常主题覆盖闪屏主题
        setTheme(R.style.AppTheme);
        setImmersionBar();
    }

    @Override
    public void initView() {
        TabHost
                .Builder
                .newBuilder()
                .setManager(getSupportFragmentManager())
                .setContainerId(R.id.fl_container)
                .setFragments(
                        FirstFragment.class,
                        SecondFragment.class,
                        ThirdFragment.class,
                        ForthFragment.class,
                        FifthFragment.class)
                .build(mViewBinding.tabHost)
                .setOnLoginListener(false, 4, LoginUtil::toLogin)
                .setOnTabChangedListener(tabIndex -> logD(TAG, "tabIndex=" + tabIndex))
                .over();
    }

    @Override
    public void initEvent() {
    }

    @Override
    public void initData() {
//        LocalRepository.getInstance().getDaoSession().getDemoBeanDao().insert(new DemoBean(null,"",1));
        CityBeanDao cityBeanDao = LocalRepository.getInstance().getCityBeanDao();
        logD("cityBeanDao", "cityBeanDao1=" + cityBeanDao);
    }

    @Override
    protected void onStart() {
        super.onStart();
        getApplication().registerComponentCallbacks(screenSizeCallbacks);
        recreateIfShortSideChanged();
    }

    @Override
    protected void onStop() {
        getApplication().unregisterComponentCallbacks(screenSizeCallbacks);
        super.onStop();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreateIfShortSideChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        logD("startTime", "startTime2=" + System.currentTimeMillis());
        recreateIfShortSideChanged();
    }

    /** 当前窗口短边与上次不同则 recreate，让 w_* 重新按短边分档。 */
    private void recreateIfShortSideChanged() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int shortSide = Math.min(dm.widthPixels, dm.heightPixels);
        if (shortSide <= 0) {
            return;
        }
        if (sLastShortSide > 0 && sLastShortSide != shortSide) {
            logD(TAG, "shortSide " + sLastShortSide + " -> " + shortSide + ", recreate");
            sLastShortSide = shortSide;
            recreate();
            return;
        }
        sLastShortSide = shortSide;
    }
}