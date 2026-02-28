package com.lihao.junengproject.Activity;

import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.ToastUtils;

import org.jetbrains.annotations.Nullable;

public abstract class BaseActivity extends AppCompatActivity
{
    private MyReceiver receiver;

    public ProgressDialog progressDialg = null;

    public ProgressDialog progressDialogwating = null;

    public ProgressDialog Dialg = null;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(getLayoutId());
//        setupTransparentNavigation();
//        setupTransparentNavigation();
//        adaptLayout();
        initView();
        initData();
        initListener();

        registerBroadcast();
    }

    /**
     * 给当前activity给予布局文件
     *
     * @return
     */
    public abstract int getLayoutId();

    /**
     * 初始化
     */
    public abstract void initView();

    /**
     * 获取数据
     */
    public abstract void initData();

    /**
     * 设置监听
     */
    public abstract void initListener();

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        unregisterReceiver(receiver);
    }

    public void showStringToastMsg(String msg) {
        ToastUtils.s(this, msg);
    }

    private void registerBroadcast()
    {
        // 注册广播接收者
        receiver = new MyReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction("exit_app");
        registerReceiver(receiver,filter);
    }

    private class MyReceiver extends BroadcastReceiver
    {

        @Override
        public void onReceive(Context context, Intent intent)
        {
            if(("exit_app").equals(intent.getAction()))
            {
                finish();
            }
        }
    }

    /**
     * 显示加载Dialog
     */
    protected void showLoadingDialog() {
        if (progressDialg == null) {
            progressDialg = new ProgressDialog(BaseActivity.this);
            progressDialg.setCancelable(false);
            progressDialg.setMessage("加载中...");
            //progressDialg.set
        }
        progressDialg.show();

    }

    /**
     * 隐藏加载Dialog
     */
    protected void hideLoadingDialog()
    {
        if (progressDialg != null) {
            progressDialg.dismiss();
        }
    }

    //显示等待进度条
    protected void showWaitingCmdDialog()
    {
        if (progressDialogwating == null) {
            progressDialogwating = new ProgressDialog(BaseActivity.this);
            progressDialogwating.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialogwating.setCancelable(false);
            progressDialogwating.setIndeterminate(false);
            progressDialogwating.setMessage("等待设备响应...");

        }
        progressDialogwating.show();

    }

    //隐藏等待进度条
    protected void hideWaitingDialog()
    {
        if (progressDialogwating != null) {
            progressDialogwating.dismiss();
        }
    }

    /**
     * 显示加载Dialog
     */
    protected void showStringLoadingDialog(String s)
    {
        if (Dialg == null) {
            Dialg = new ProgressDialog(BaseActivity.this);
            Dialg.setCancelable(false);
            Dialg.setMessage(s);
        }
        Dialg.show();

    }

    /**
     * 隐藏加载Dialog
     */
    protected void hideStringLoadingDialog()
    {
        if (Dialg != null) {
            Dialg.dismiss();
        }
    }

    private void setupTransparentNavigation()
    {
        Window window = getWindow();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 1. 设置导航栏透明
            window.setNavigationBarColor(Color.TRANSPARENT);

            // 2. 清除导航栏的半透明标志
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);

            // 3. 设置窗口可以绘制系统栏背景
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);

            // 4. 让内容延伸到导航栏区域
            int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
            systemUiVisibility |= View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;  // 关键：延伸到导航栏

            // 5. 确保内容不延伸到状态栏
            systemUiVisibility &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;  // 关键：不延伸到状态栏

            window.getDecorView().setSystemUiVisibility(systemUiVisibility);

            // 6. 设置状态栏颜色（保持不变，使用主题色）
            TypedValue typedValue = new TypedValue();
            getTheme().resolveAttribute(R.attr.colorPrimary, typedValue, true);
            window.setStatusBarColor(Color.BLACK);

            // 7. 根据状态栏背景色设置状态栏图标颜色
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                boolean isLightStatusBar = isLightColor(typedValue.data);
                if (false) {
                    systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                } else {
                    systemUiVisibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                }
                window.getDecorView().setSystemUiVisibility(systemUiVisibility);
            }

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            // Android 4.4 兼容处理
            window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        }
    }



    private void adaptLayout() {
        // 为根布局添加状态栏边距
        View rootView = findViewById(android.R.id.content);
        if (rootView != null) {
            rootView.setPadding(
                    rootView.getPaddingLeft(),
                    getStatusBarHeight(),
                    rootView.getPaddingRight(),
                    rootView.getPaddingBottom()
            );
        }
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier(
                "status_bar_height", "dimen", "android"
        );
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    /**
     * 判断颜色是否为浅色
     */
    private boolean isLightColor(int color) {
        double darkness = 1 - (0.299 * Color.red(color) +
                0.587 * Color.green(color) +
                0.114 * Color.blue(color)) / 255;
        return darkness < 0.5;
    }

}
