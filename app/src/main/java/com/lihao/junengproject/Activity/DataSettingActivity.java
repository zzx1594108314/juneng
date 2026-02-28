package com.lihao.junengproject.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.lihao.junengproject.Bean.BoilersPara;
import com.lihao.junengproject.Bean.TabData;
import com.lihao.junengproject.Fragment.TabAFragment;
import com.lihao.junengproject.Fragment.TabBFragment;
import com.lihao.junengproject.Fragment.TabCFragment;
import com.lihao.junengproject.Fragment.TabDFragment;
import com.lihao.junengproject.R;
import com.lihao.junengproject.adapter.DynamicTabAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataSettingActivity extends BaseActivity implements View.OnClickListener
{
    private ImageView backIv;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private DynamicTabAdapter adapter;

    /**
     * The Serialnumber.
     */
    private String serialnumber;
    /**
     * The M device.
     */
    private String mDevice;
    /**
     * The Apikey.
     */
    private String apikey;

    //主机数量
    private String boilerCount;

    private List<BoilersPara> list_para = new ArrayList<>();

    // 模拟动态数据
    private List<TabData> tabDataList = new ArrayList<>();

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.img_back:
                finish();
                break;
            default:
                break;
        }
    }

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_data_set;
    }

    @SuppressLint("NewApi")
    @Override
    public void initView()
    {
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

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
            // 旧版本（API < 30）使用 SYSTEM_UI_FLAG
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }

        backIv = findViewById(R.id.img_back);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
    }

    @Override
    public void initData()
    {

        Intent intent = getIntent();
        if (intent != null)
        {
            serialnumber = intent.getStringExtra("serialnumber");
            mDevice = intent.getStringExtra("oid");
            apikey = intent.getStringExtra("apikey");
            list_para = (List<BoilersPara>) intent.getSerializableExtra("right_list");
            boilerCount = intent.getStringExtra("count");
        }

//        TabAFragment.getInstance(list_para, mDevice, apikey, serialnumber);
//        TabBFragment.getInstance(list_para, mDevice, apikey, serialnumber);
//        TabCFragment.getInstance(list_para, mDevice, apikey, serialnumber);
//        TabDFragment.getInstance(list_para, mDevice, apikey, serialnumber);
        loadDynamicData();
        setupTabs();
    }

    @Override
    public void initListener()
    {
        backIv.setOnClickListener(this);
    }

    private void loadDynamicData()
    {
        // 清空现有数据
        tabDataList.clear();

        // 模拟获取动态字段数量（1-4个）
        int tabCount = 4; // 生成1-4的随机数

        for (int i = 0; i < tabCount; i++)
        {
            TabData tabData = new TabData();
            tabData.setId("tab_" + i);
            tabData.setTitle((i + 1) + "号机");
            tabData.setFragmentClass(getFragmentClass(i));

            tabDataList.add(tabData);
        }
    }

    /**
     * 设置 TAB
     */
    private void setupTabs()
    {
        if (tabDataList.isEmpty())
        {
            // 没有数据时显示提示
            showNoDataView();
            return;
        }


        // 创建适配器
        adapter = new DynamicTabAdapter(this, tabDataList);
        viewPager.setAdapter(adapter);

        // 连接 TabLayout 和 ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
        {
            TabData tabData = tabDataList.get(position);

            // 设置 TAB 标题
            tab.setText(tabData.getTitle());

            // 设置 TAB 图标（可选）
//            if (tabData.getIconResId() != 0) {
//                tab.setIcon(tabData.getIconResId());
//            }
        }).attach();

        // 根据 TAB 数量调整样式
        adjustTabStyle();

        // 监听 TAB 切换
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener()
        {
            @Override
            public void onTabSelected(TabLayout.Tab tab)
            {
                // TAB 选中时的处理
                Log.d("DynamicTab", "Tab selected: " + tab.getText());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab)
            {
                // TAB 未选中时的处理
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab)
            {
                // TAB 重新选中时的处理
            }
        });
    }

    /**
     * 根据 TAB 数量调整样式
     */
    private void adjustTabStyle()
    {
        int tabCount = tabDataList.size();

//        if (tabCount == 1)
//        {
//            // 只有一个 TAB 时，隐藏指示器
//            tabLayout.setSelectedTabIndicator(null);
//            // 设置 TAB 宽度为 MATCH_PARENT
//            for (int i = 0; i < tabLayout.getTabCount(); i++)
//            {
//                TabLayout.Tab tab = tabLayout.getTabAt(i);
//                if (tab != null && tab.getCustomView() == null)
//                {
//                    TextView tabView = (TextView) LayoutInflater.from(this)
//                            .inflate(R.layout.layout_single_tab, null);
//                    tabView.setText(tab.getText());
//                    tab.setCustomView(tabView);
//                }
//            }
//        } else if (tabCount <= 4)
            // 2-4 个 TAB，设置等宽分布
            tabLayout.setTabMode(TabLayout.MODE_FIXED);
            tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
    }

    private Fragment getFragmentClass(int position)
    {
        Class<?>[] fragments = {
                TabAFragment.class,
                TabAFragment.class,
                TabAFragment.class,
                TabAFragment.class
        };

        List<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(TabAFragment.getInstance(list_para, mDevice, apikey, serialnumber));
        fragmentList.add(TabBFragment.newInstance());
        fragmentList.add(TabBFragment.newInstance());
        fragmentList.add(TabAFragment.newInstance());
        return fragmentList.get(position);
    }

    private void showNoDataView()
    {
        TextView noDataView = findViewById(R.id.tv_no_data);
        if (noDataView != null)
        {
            noDataView.setVisibility(View.VISIBLE);
            tabLayout.setVisibility(View.GONE);
            viewPager.setVisibility(View.GONE);
        }
    }

}
