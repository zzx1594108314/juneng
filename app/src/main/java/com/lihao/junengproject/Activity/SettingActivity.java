package com.lihao.junengproject.Activity;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.Intents;

public class SettingActivity extends BaseActivity implements View.OnClickListener
{
    private ImageView mBack;

    private LinearLayout myLayout;

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.img_back:
                finish();
                break;
            case R.id.my_layout:
                Intents.getIntents().Intent(SettingActivity.this, DataSettingActivity.class);
                break;
            default:
                break;
        }
    }

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_setting;
    }

    @SuppressLint("NewApi")
    @Override
    public void initView()
    {
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
        {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null)
            {
                controller.hide(WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else
        {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }
    }

    @Override
    public void initData()
    {
        mBack = findViewById(R.id.img_back);
        myLayout = findViewById(R.id.my_layout);
    }

    @Override
    public void initListener()
    {
        mBack.setOnClickListener(this);
        myLayout.setOnClickListener(this);
    }
}
