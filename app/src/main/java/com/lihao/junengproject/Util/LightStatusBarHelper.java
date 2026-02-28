package com.lihao.junengproject.Util;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import com.lihao.junengproject.R;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class LightStatusBarHelper
{
    /**
     * 设置浅色状态栏（白色/浅色）和黑色图标
     *
     * @param activity 当前Activity
     * @param statusBarColor 状态栏颜色（推荐浅色）
     */
    public static void setLightStatusBarWithBlackIcons(Activity activity, int statusBarColor) {
        Window window = activity.getWindow();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 1. 设置状态栏背景为浅色
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(statusBarColor);

            // 2. 设置状态栏图标为黑色（深色模式）
            setDarkStatusBarIcons(window, true);

        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            // Android 4.4 兼容处理
            window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);

            // 创建浅色状态栏占位视图
//            addLightStatusBarPlaceholder(activity, statusBarColor);
        }

        // 3. 适配国产手机
        adaptChineseManufacturersForDarkIcons(activity);
    }

    /**
     * 设置状态栏图标颜色
     * @param window 窗口对象
     * @param darkIcons 是否为深色图标（黑色）
     */
    @TargetApi(Build.VERSION_CODES.M)
    private static void setDarkStatusBarIcons(Window window, boolean darkIcons) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decorView = window.getDecorView();
            int systemUiVisibility = decorView.getSystemUiVisibility();

            if (darkIcons) {
                // 设置黑色图标（深色模式）
                systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                // 设置白色图标（浅色模式）
                systemUiVisibility &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }

            decorView.setSystemUiVisibility(systemUiVisibility);
        }
    }

    /**
     * 添加状态栏占位视图（Android 4.4）
     */
    private static void addLightStatusBarPlaceholder(Activity activity, int color) {
        ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();

        // 检查是否已有占位视图
//        for (int i = 0; i < decorView.getChildCount(); i++) {
//            if (decorView.getChildAt(i).getId() == R.id.status_bar_placeholder) {
//                return;
//            }
//        }
//
//        // 创建占位视图
//        View statusBarPlaceholder = new View(activity);
//        statusBarPlaceholder.setId(R.id.status_bar_placeholder);
//        statusBarPlaceholder.setBackgroundColor(color);
//
//        // 设置高度为状态栏高度
//        int statusBarHeight = getStatusBarHeight(activity);
//        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT, statusBarHeight
//        );
//        statusBarPlaceholder.setLayoutParams(params);
//
//        // 添加到根布局
//        decorView.addView(statusBarPlaceholder);
    }

    /**
     * 适配国产手机厂商的深色图标
     */
    private static void adaptChineseManufacturersForDarkIcons(Activity activity) {
        String manufacturer = Build.MANUFACTURER.toLowerCase();

        try {
            if (manufacturer.contains("xiaomi")) {
                adaptXiaomiForDarkIcons(activity);
            } else if (manufacturer.contains("huawei") || manufacturer.contains("honor")) {
                adaptHuaweiForDarkIcons(activity);
            } else if (manufacturer.contains("oppo")) {
                adaptOppoForDarkIcons(activity);
            } else if (manufacturer.contains("vivo")) {
                adaptVivoForDarkIcons(activity);
            } else if (manufacturer.contains("meizu")) {
                adaptMeizuForDarkIcons(activity);
            }
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt Chinese manufacturer failed: " + e.getMessage());
        }
    }

    /**
     * 适配小米手机深色图标
     */
    private static void adaptXiaomiForDarkIcons(Activity activity) {
        try {
            Window window = activity.getWindow();
            Class<? extends Window> clazz = window.getClass();

            // MIUI 8-10
            Class<?> layoutParams = Class.forName("android.view.MiuiWindowManager$LayoutParams");
            Field field = layoutParams.getField("EXTRA_FLAG_STATUS_BAR_DARK_MODE");
            int darkModeFlag = field.getInt(layoutParams);

            Method extraFlagField = clazz.getMethod("setExtraFlags", int.class, int.class);

            // 设置深色图标
            extraFlagField.invoke(window, darkModeFlag, darkModeFlag);
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt Xiaomi failed: " + e.getMessage());
        }
    }

    /**
     * 适配华为/荣耀手机深色图标
     */
    private static void adaptHuaweiForDarkIcons(Activity activity) {
        try {
            Window window = activity.getWindow();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
                systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                window.getDecorView().setSystemUiVisibility(systemUiVisibility);
            }
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt Huawei failed: " + e.getMessage());
        }
    }

    /**
     * 适配 OPPO 手机深色图标
     */
    private static void adaptOppoForDarkIcons(Activity activity) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Window window = activity.getWindow();
                int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
                systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                window.getDecorView().setSystemUiVisibility(systemUiVisibility);
            }
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt OPPO failed: " + e.getMessage());
        }
    }

    /**
     * 适配 VIVO 手机深色图标
     */
    private static void adaptVivoForDarkIcons(Activity activity) {
        try {
            Window window = activity.getWindow();
            int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
            systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            window.getDecorView().setSystemUiVisibility(systemUiVisibility);
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt VIVO failed: " + e.getMessage());
        }
    }

    /**
     * 适配魅族手机深色图标
     */
    private static void adaptMeizuForDarkIcons(Activity activity) {
        try {
            Window window = activity.getWindow();
            WindowManager.LayoutParams params = window.getAttributes();

            try {
                Field darkFlag = WindowManager.LayoutParams.class.getDeclaredField("MEIZU_FLAG_DARK_STATUS_BAR_ICON");
                Field meizuFlags = WindowManager.LayoutParams.class.getDeclaredField("meizuFlags");

                darkFlag.setAccessible(true);
                meizuFlags.setAccessible(true);

                int bit = darkFlag.getInt(null);
                int value = meizuFlags.getInt(params);
                value |= bit; // 设置深色图标

                meizuFlags.setInt(params, value);
                window.setAttributes(params);
            } catch (NoSuchFieldException e) {
                // 使用标准方法
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
                    systemUiVisibility |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    window.getDecorView().setSystemUiVisibility(systemUiVisibility);
                }
            }
        } catch (Exception e) {
            Log.e("StatusBarHelper", "Adapt Meizu failed: " + e.getMessage());
        }
    }

    /**
     * 获取状态栏高度
     */
    public static int getStatusBarHeight(Context context) {
        int result = 0;
        int resourceId = context.getResources().getIdentifier(
                "status_bar_height", "dimen", "android"
        );

        if (resourceId > 0) {
            result = context.getResources().getDimensionPixelSize(resourceId);
        }

        return result;
    }

    /**
     * 判断颜色是否为深色
     */
    public static boolean isDarkColor(int color) {
        double darkness = 1 - (0.299 * Color.red(color) +
                0.587 * Color.green(color) +
                0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    /**
     * 根据状态栏背景色自动设置图标颜色
     */
    public static void autoSetStatusBarIcons(Activity activity, int statusBarColor) {
        if (isDarkColor(statusBarColor)) {
            // 深色背景，设置白色图标
            setLightStatusBarIcons(activity, false);
        } else {
            // 浅色背景，设置黑色图标
            setLightStatusBarIcons(activity, true);
        }
    }

    /**
     * 设置状态栏图标颜色
     */
    public static void setLightStatusBarIcons(Activity activity, boolean darkIcons) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decorView = activity.getWindow().getDecorView();
            int flags = decorView.getSystemUiVisibility();

            if (darkIcons) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }

            decorView.setSystemUiVisibility(flags);
        }

        // 适配国产手机
//        adaptChineseManufacturers(activity, darkIcons);
    }
}
