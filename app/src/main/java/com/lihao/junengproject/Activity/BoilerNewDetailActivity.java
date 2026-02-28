package com.lihao.junengproject.Activity;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.lihao.junengproject.Bean.BoilersPara;
import com.lihao.junengproject.Custom.MarqueeTextView;
import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.BrocastReceiverUtil;
import com.lihao.junengproject.Util.TimeUtil;
import com.lihao.junengproject.Util.Token;
import com.wby.utility.ToastUtil;

import net.lemonsoft.lemonbubble.LemonBubble;
import net.lemonsoft.lemonhello.LemonHello;
import net.lemonsoft.lemonhello.LemonHelloAction;
import net.lemonsoft.lemonhello.LemonHelloInfo;
import net.lemonsoft.lemonhello.LemonHelloView;
import net.lemonsoft.lemonhello.interfaces.LemonHelloActionDelegate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class BoilerNewDetailActivity extends BaseActivity implements View.OnClickListener
{
    private static final String FLAG_KAI_GUAN_1 = "1";
    private static final String FLAG_KAI_GUAN_2 = "2";
    private static final String FLAG_KAI_GUAN_3 = "3";
    private static final String FLAG_KAI_GUAN_4 = "4";
    private static final String TAG = "BoilerNewDetailActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    private ImageView centerIv;
    private GifDrawable gifDrawable;
    private boolean isPlaying = true;
    private TextView yaliTv;

    private ImageView startBt;
    private ImageView setBt;
    private ImageView sdBt;

    private TextView ydName;
    private TextView yanDaoTv;
    private TextView zqName;
    private TextView zhengqiTv;
    private TextView fjName;
    private TextView fengjiTv;
    private TextView speedTv;
    private TextView hcsTv;

    private TextView btnTv1;
    private TextView btnTv2;
    private TextView btnTv3;
    private TextView btnTv4;

    private ImageView image1;
    private ImageView image2;
    private ImageView image3;
    private ImageView image4;

    private ImageView fengjiIv;
    private ImageView shuibengIv;
    private ImageView huoyanIv;
    private ImageView dianhuoIv;
    private ImageView minghuoIv;
    private ImageView fazuIv;

    private ImageView superWaterIv;
    private TextView superWaterTv;

    private MarqueeTextView warnInfoTv;
    private ImageView warnTipIv;

    private ImageView shuiweiIv;

    private TextView allStartTv;
    private TextView allStopTv;

    private String serialnumber;
    private String mDevice;
    private String apikey;

    //7002
    private String Qtwo;
    /**
     * 7003标志位
     */
    private String boilerCount;

    private String model;

    private int time = 0;

    private boolean ispost = false;

    private Timer timer;

    private Timer setTimer;

    private String title = "", msg = "", action = "", order = "", select = "remotelock";

    private String toasttrue = "";

    private String toastfalse = "";

    //号机隐显
    private String btnIsHide = "15";

    private ArrayList<BoilersPara> list_alert = new ArrayList<BoilersPara>();

    private int [] kaiguan1 = new int[9];
    private int [] kaiguan2 = new int[9];
    private int [] kaiguan3 = new int[9];
    private int [] kaiguan4 = new int[9];
    private int [] state1 = new int[8];
    private int [] state2 = new int[8];
    private int [] state3 = new int[8];
    private int [] state4 = new int[8];

    private int [] showArray = new int[4];

    private List<BoilersPara> moni1 = new ArrayList<>();
    private List<BoilersPara> moni2 = new ArrayList<>();
    private List<BoilersPara> moni3 = new ArrayList<>();
    private List<BoilersPara> moni4 = new ArrayList<>();

    private List<BoilersPara> list = new ArrayList<>();
    /**
     * The List para.
     */
    private ArrayList<BoilersPara> list_para = new ArrayList<BoilersPara>();//总的参数

    private HashMap<String, String> hashMap = new HashMap<>();

    private HashMap<String, String> timeMap = new HashMap<>();

    private String addrStr;

    private boolean isOnpause = true;

    private int numType = 1;

    private CountDownLatch latch;

    /**
     * 返回的正常数据
     */
//    private ArrayList<BoilersPara> list_right = new ArrayList<BoilersPara>();

    BroadcastReceiver issend = new BroadcastReceiver()
    {
        @Override
        public void onReceive(Context context, Intent intent)
        {
            Log.i("刷新", "刷新zz");
            boolean send = intent.getBooleanExtra("issend", false);
            if (send)
            {
                ispost = true;
            } else
            {
                ispost = false;
            }

        }
    };


    @Override
    public int getLayoutId()
    {
        return R.layout.activity_boilerdetail;
    }

    @SuppressLint("NewApi")
    @Override
    public void initView()
    {
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,  // 隐藏状态栏
                WindowManager.LayoutParams.FLAG_FULLSCREEN   // 应用到窗口
        );

        Window window = getWindow();
        // 1. 设置状态栏/导航栏透明
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);

        // 2. 允许内容延伸到系统窗口区域
        window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION  // 布局延伸到导航栏
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE         // 保持布局稳定
        );

        // 3. 使用 WindowInsetsController 控制导航栏显示（API 30+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
        {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null)
            {
                // 隐藏导航栏（可选，根据需求）
                controller.hide(WindowInsets.Type.navigationBars());
                // 设置沉浸式行为：滑动边缘时显示导航栏，松手后自动隐藏
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else
        {
            // 旧版本（API < 30）使用 SYSTEM_UI_FLAG
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION  // 隐藏导航栏
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY  // 粘性沉浸式（滑动时显示，松手隐藏）
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }

        IntentFilter filter3 = new IntentFilter("com.broadcast.issend");
        registerReceiver(issend, filter3);

        centerIv = findViewById(R.id.centerIv);
        yaliTv = findViewById(R.id.yali);
        startBt = findViewById(R.id.start_bt);
        setBt = findViewById(R.id.set_button);
        sdBt = findViewById(R.id.sd_button);
        ydName  = findViewById(R.id.name1);
        yanDaoTv = findViewById(R.id.yandao);
        zqName  = findViewById(R.id.name2);
        zhengqiTv = findViewById(R.id.zhengqi);
        fjName  = findViewById(R.id.name3);
        fengjiTv = findViewById(R.id.fengji_text);
        speedTv = findViewById(R.id.speed_text);
        btnTv1 = findViewById(R.id.first_text);
        btnTv2 = findViewById(R.id.two_text);
        btnTv3 = findViewById(R.id.three_text);
        btnTv4 = findViewById(R.id.four_text);
        shuiweiIv = findViewById(R.id.shuiwei_state);
        image1 = findViewById(R.id.gaoya);
        image2 = findViewById(R.id.chaowen);
        image3 = findViewById(R.id.ranqiyali);
        image4 = findViewById(R.id.fengya);
        superWaterIv = findViewById(R.id.super_water);
        superWaterTv = findViewById(R.id.super_text);
        fengjiIv = findViewById(R.id.fengji);
        shuibengIv = findViewById(R.id.shuibeng);
        huoyanIv = findViewById(R.id.huoyan);
        dianhuoIv = findViewById(R.id.dianhuo);
        minghuoIv = findViewById(R.id.minghuo);
        fazuIv = findViewById(R.id.fazu);
        hcsTv = findViewById(R.id.hcs_text);
        allStartTv = findViewById(R.id.start_text);
        allStopTv = findViewById(R.id.stop_text);
        warnInfoTv = findViewById(R.id.warn_info);
        warnTipIv = findViewById(R.id.warn_tip);
    }

    @Override
    public void initData()
    {
        loadGifWithPause();

        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);

        Intent it = getIntent();
        serialnumber = it.getStringExtra("serialnumber");
        mDevice = it.getStringExtra("oid");
        apikey = it.getStringExtra("apikey");
        model = it.getStringExtra("model");
        Qtwo = it.getStringExtra("Qtwo");
        btnIsHide = it.getStringExtra("Qthree");
        MyApplication.sp.setSerialnumber(serialnumber);
        MyApplication.sp.SetOid(mDevice);

        showBtnVisiable();
//        getBoilerPara();
        getBoilerParaNew();
    }

    @Override
    public void initListener()
    {
        startBt.setOnClickListener(this);
        setBt.setOnClickListener(this);
        sdBt.setOnClickListener(this);
        btnTv1.setOnClickListener(this);
        btnTv2.setOnClickListener(this);
        btnTv3.setOnClickListener(this);
        btnTv4.setOnClickListener(this);
        allStartTv.setOnClickListener(this);
        allStopTv.setOnClickListener(this);
    }

    private void showBtnVisiable()
    {
        showArray = getLowest4Bits(btnIsHide);
        if (showArray[0] == 0)
        {
            btnTv4.setVisibility(View.GONE);
        }
        else
        {
            btnTv4.setVisibility(View.VISIBLE);
        }
        if (showArray[1] == 0)
        {
            btnTv3.setVisibility(View.GONE);
        }
        else
        {
            btnTv3.setVisibility(View.VISIBLE);
        }
        if (showArray[2] == 0)
        {
            btnTv2.setVisibility(View.GONE);
        }
        else
        {
            btnTv2.setVisibility(View.VISIBLE);
        }
        if (showArray[3] == 0)
        {
            btnTv1.setVisibility(View.GONE);
        }
        else
        {
            btnTv1.setVisibility(View.VISIBLE);
        }
    }


    private void getBoilerParaNew()
    {
        showLoadingDialog();
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("Q2", Qtwo);
            params.put("model", model);
            params.put("ismqtt", "1");
            httpExecutor.postFormAsync(Api.GetBoilersPara, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
//                    hideLoadingDialog();
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            list_para.clear();
                            JSONArray oba = object.getJSONArray("data");
                            for (int i = 0; i < oba.length(); i++)
                            {
                                JSONObject op = oba.getJSONObject(i);
                                BoilersPara bp = new BoilersPara();
                                bp.setAddr(op.getString("addr"));
                                bp.setAddr_int(IntToHex(op.getString("paraaddr")));
                                bp.setName(op.getString("name"));
                                bp.setKind(op.getString("parakind"));
                                bp.setLen(op.getString("paralen"));
                                bp.setVisiable(op.getString("visiable"));
                                bp.setUnit(op.getString("unit"));
                                bp.setFlagOn(op.getString("flagon"));
                                bp.setFlagOff(op.getString("flagoff"));
                                bp.setBeiShu(op.getString("beishu"));
                                list_para.add(bp);
                            }
                            refresh();
                        }
                    } catch (Exception e)
                    {
                        Log.i("getBoilerPara", e.toString());
                    }
                }

                @Override
                public void onFailure(int errorCode, String errorMessage)
                {
                    hideLoadingDialog();
                }

                @Override
                public void onProgress(long bytesWritten, long totalBytes)
                {

                }
            }, TAG);
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private String IntToHex(String str)
    {
        try
        {
            String hexStr = Integer.toHexString(Integer.parseInt(str));
            return hexStr;
        } catch (Exception e)
        {
            return "";
        }

    }

    private void refresh()
    {
        cancelTimer();
        timer = new Timer();
        TimerTask timerTask = new TimerTask()
        {
            @Override
            public void run()
            {
//                getBoilerData();
                getBoilerDataNew();
                Log.i("zzxrefresh", "refresh BoilerNewDetailActivity");
            }
        };
        timer.schedule(timerTask, 0, 5000);
    }

    private void cancelTimer()
    {
        if (timer != null)
        {
            timer.cancel();
        }
    }

    private void cancelSetTimer()
    {
        if (setTimer != null)
        {
            setTimer.cancel();
        }
    }

    @SuppressLint("CheckResult")
    private void loadGifWithPause()
    {

        Glide.with(this).asGif().load(R.raw.yl).into(new CustomTarget<GifDrawable>()
        {
            @Override
            public void onResourceReady(GifDrawable resource, Transition<? super GifDrawable> transition)
            {
                isPlaying = false;
                // 保存引用
                gifDrawable = resource;

                handleGifSafely(resource, centerIv);
            }

            @Override
            public void onLoadCleared(Drawable placeholder)
            {
                centerIv.setImageDrawable(null);
            }
        });
    }

    private void handleGifSafely(GifDrawable gifDrawable, ImageView imageView)
    {
        try
        {
            // 设置到 ImageView
            imageView.setImageDrawable(gifDrawable);
            // 如果需要暂停，先检查状态
            if (gifDrawable != null)
            {
                // 暂停动画
                gifDrawable.stop();
            }
        } catch (Exception e)
        {
            Log.i("SafeGifLoader", "Error handling GIF: " + e.getMessage());
            // 可以设置一个默认图片
            imageView.setImageResource(R.mipmap.ic_gif_pic);
        }
    }

    private void toggleGifPlayback()
    {

        if (gifDrawable == null)
        {
            return;
        }

        if (isPlaying)
        {
            // 当前正在播放 → 暂停
            gifDrawable.stop();
//            isPlaying = false;
        } else
        {
            // 当前已暂停 → 播放
            gifDrawable.start();
//            isPlaying = true;
        }
    }

    private void getBoilerDataNew()
    {
        if (ispost)
        {
            return;
        }
        try
        {
            Token.main(mDevice, apikey);
        } catch (UnsupportedEncodingException e)
        {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e)
        {
            e.printStackTrace();
        } catch (InvalidKeyException e)
        {
            e.printStackTrace();
        }

        try
        {
            String Url = "https://iot-api.heclouds.com/thingmodel/query-device-property";
            Map<String, String> params = new HashMap<>();
            params.put("product_id", mDevice);
            params.put("device_name", serialnumber);
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", Token.TOKEN);
            httpExecutor.getAsync(Url, headers, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try
                    {

                        JSONObject object = new JSONObject(response);
                        if (object.getString("code").equals("0"))
                        {
                            JSONArray oba = object.getJSONArray("data");
                            list_alert.clear();
                            for (int i = 1; i < oba.length(); i++)
                            {
                                JSONObject op = oba.getJSONObject(i);
                                boolean resultOne = op.has("value");
                                boolean resultTwo = op.has("time");
                                if (resultOne && resultTwo)
                                {
                                    addrStr = op.getString("identifier");
                                    hashMap.put(op.getString("identifier"), op.getString("value"));
                                    timeMap.put(op.getString("identifier"),
                                            TimeUtil.getTimeFromTimeStamp(Long.parseLong(op.getString("time"))));
                                }
                            }


                            for (BoilersPara para : list_para)
                            {
                                para.setCreateTime(timeMap.get(para.getAddr()));
                                para.setValue(hashMap.get(para.getAddr()) == null ? "0" : hashMap.get(para.getAddr()));
                                if (para.getAddr().startsWith("M"))
                                {
                                    if (para.getValue() == null)
                                    {
                                        para.setValue("0");
                                    }
                                    if (!para.getValue().equals("0"))
                                    {
                                        list_alert.add(para);
                                    }
                                }

                            }

                            hideLoadingDialog();

                            setCheck(list_para);
                            showTemperature(list_para);
                            showWarnInfo();

//                        TabAFragment.getInstance(list_para, mDevice, apikey, serialnumber);
//                        BoilerOperateCFragment.getInstance(list_para);
//                        BoilerOperateDFragment.getInstance(list_para, mDevice, apikey, ismqtt, serialnumber);
//                        BoilerOperateBFragment.getInstance(list_alert);
                            Intent intent = new Intent(BrocastReceiverUtil.BOILER_MESSAGE);
                            intent.putExtra("right_list", list_para);
                            intent.putExtra("alert_list", list_alert);
                            intent.putExtra("oid", mDevice);
                            intent.putExtra("apikey", apikey);
                            intent.putExtra("ismqtt", "1");
                            intent.putExtra("serialnumber", serialnumber);
                            //发送本地广播
                            BrocastReceiverUtil.getLocalBroadcastManager(getApplicationContext()).sendBroadcast(intent);
                        }
                    } catch (Exception e)
                    {
                        if (isOnpause)
                        {
                            ToastUtil.showToast(BoilerNewDetailActivity.this, addrStr + " 参数异常");
                        }
                        Log.i("getBoilerData", e.toString());
                    }
                }

                @Override
                public void onFailure(int errorCode, String errorMessage)
                {
                    hideLoadingDialog();
                }

                @Override
                public void onProgress(long bytesWritten, long totalBytes)
                {

                }
            }, TAG);
        } catch (Exception e)
        {
            e.printStackTrace();
        }

    }

    private void setCheck(List<BoilersPara> list_right)
    {
        String valueK = null;
        String valueS = null;
        for (int i = 0; i < list_right.size(); i++)
        {
            if (list_right.get(i).getAddr().startsWith("K"))
            {
                valueK = list_right.get(i).getValue();
                if (FLAG_KAI_GUAN_1.equals(list_right.get(i).getFlagOn()))
                {
                    kaiguan1 = stringTo9BitBinaryArray(valueK);
                }
                else if (FLAG_KAI_GUAN_2.equals(list_right.get(i).getFlagOn()))
                {
                    kaiguan2 = stringTo9BitBinaryArray(valueK);
                }
                else if (FLAG_KAI_GUAN_3.equals(list_right.get(i).getFlagOn()))
                {
                    kaiguan3 = stringTo9BitBinaryArray(valueK);
                }
                else if (FLAG_KAI_GUAN_4.equals(list_right.get(i).getFlagOn()))
                {
                    kaiguan4 = stringTo9BitBinaryArray(valueK);
                }

            }
            else if (list_right.get(i).getAddr().startsWith("S"))
            {
                valueS = list_right.get(i).getValue();
                if (FLAG_KAI_GUAN_1.equals(list_right.get(i).getFlagOn()))
                {
                    state1 = toBinaryIntArray(valueS);
                }
                else if (FLAG_KAI_GUAN_2.equals(list_right.get(i).getFlagOn()))
                {
                    state2 = toBinaryIntArray(valueS);
                }
                else if (FLAG_KAI_GUAN_3.equals(list_right.get(i).getFlagOn()))
                {
                    state3 = toBinaryIntArray(valueS);
                }
                else if (FLAG_KAI_GUAN_4.equals(list_right.get(i).getFlagOn()))
                {
                    state4 = toBinaryIntArray(valueS);
                }
            }
        }

        showOnOff();
    }

    private int[] toBinaryIntArray(String str) {
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("输入字符串不能为空或null");
        }

        int num;
        try {
            num = Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "无效的十进制整数: '" + str.trim() + "'", e);
        }

        int[] bits = new int[8];
        for (int i = 0; i < 8; i++) {
            bits[i] = (num >> (7 - i)) & 1; // 直接取0/1整数值
        }
        return bits;
    }

    private int[] stringTo9BitBinaryArray(String numberStr) {
        int number;
        try {
            number = Integer.parseInt(numberStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("输入必须是有效的数字字符串");
        }

        int[] bits = new int[9];
        for (int i = 0; i < 9; i++) {
            // 从高位到低位提取 (8-i 确保第0位是最高位)
            bits[i] = (number >> (8 - i)) & 1;
        }
        return bits;
    }

    private int[] getLowest4Bits(String str) {
        if (str == null || str.trim().isEmpty()) {
            throw new IllegalArgumentException("输入字符串不能为空或null");
        }

        long num;
        try {
            num = Long.parseLong(str.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "无效的十进制整数: '" + str.trim() + "'", e);
        }

        int low4 = (int)(num & 0x0F);

        int[] bits = new int[4];
        for (int i = 0; i < 4; i++) {
            bits[i] = (low4 >> (3 - i)) & 1;
        }
        return bits;
    }

    private void showOnOff()
    {
        int gy;
        int cw;
        int rqyl;
        int fy;
        int cgsw;
        int hy;

        int yx;
        int sd;
        int fj;
        int sb;
        int dh;
        int mh;
        int rq;
        int hcs;

        switch (numType)
        {
            case 1:
                int lowest1 = kaiguan1[6]*4 + kaiguan1[7]*2 + kaiguan1[8];
                gy = kaiguan1[5];
                cw = kaiguan1[4];
                rqyl = kaiguan1[3];
                fy = kaiguan1[2];
                cgsw = kaiguan1[1];
                hy = kaiguan1[0];
                setOnOffValue(lowest1, gy, cw, rqyl, fy, cgsw, hy);

                yx = state1[7];
                sd = state1[6];
                fj = state1[5];
                sb = state1[4];
                dh = state1[3];
                mh = state1[2];
                rq = state1[1];
                hcs = state1[0];
                //后吹扫进行中，请稍后
                showStateValue(yx, sd, fj, sb, dh, mh, rq, hcs);
                break;
            case 2:
                int lowest2 = kaiguan2[5]*4 + kaiguan2[6]*2 + kaiguan3[7];
                gy = kaiguan2[4];
                cw = kaiguan2[3];
                rqyl = kaiguan2[2];
                fy = kaiguan2[1];
                cgsw = kaiguan1[0];
                hy = kaiguan1[0];
                setOnOffValue(lowest2, gy, cw, rqyl, fy, cgsw, hy);

                yx = state2[7];
                sd = state2[6];
                fj = state2[5];
                sb = state2[4];
                dh = state2[3];
                mh = state2[2];
                rq = state2[1];
                hcs = state2[0];
                showStateValue(yx, sd, fj, sb, dh, mh, rq, hcs);
                break;
            case 3:
                int lowest3 = kaiguan3[5]*4 + kaiguan3[6]*2 + kaiguan3[7];
                gy = kaiguan3[4];
                cw = kaiguan3[3];
                rqyl = kaiguan3[2];
                fy = kaiguan3[1];
                cgsw = kaiguan1[0];
                hcs = kaiguan1[0];
                setOnOffValue(lowest3, gy, cw, rqyl, fy, cgsw, hcs);

                yx = state3[7];
                sd = state3[6];
                fj = state3[5];
                sb = state3[4];
                dh = state3[3];
                mh = state3[2];
                rq = state3[1];
                hcs = state3[0];
                showStateValue(yx, sd, fj, sb, dh, mh, rq, hcs);
                break;
            case 4:
                int lowest4 = kaiguan4[5]*4 + kaiguan4[6]*2 + kaiguan4[7];
                gy = kaiguan4[4];
                cw = kaiguan4[3];
                rqyl = kaiguan4[2];
                fy = kaiguan4[1];
                cgsw = kaiguan1[0];
                hy = kaiguan1[0];
                setOnOffValue(lowest4, gy, cw, rqyl, fy, cgsw, hy);

                yx = state4[7];
                sd = state4[6];
                fj = state4[5];
                sb = state4[4];
                dh = state4[3];
                mh = state4[2];
                rq = state4[1];
                hcs = state4[0];
                showStateValue(yx, sd, fj, sb, dh, mh, rq, hcs);
                break;
        }
    }

    /**
     * 显示温度,模拟量
     *
     * @param list_right
     */
    private void showTemperature(List<BoilersPara> list_right)
    {
        //根据字段flagOn设置1，2，3，4号机，key:value  zzx
        if (moni1 != null)
        {
            moni1.clear();
        }
        if (moni2 != null)
        {
            moni2.clear();
        }
        if (moni3 != null)
        {
            moni3.clear();
        }
        if (moni4 != null)
        {
            moni4.clear();
        }
        for (int i = 0; i < list_right.size(); i++)
        {
            if (list_right.get(i).getAddr_int().startsWith("2") && "1".equals(list_right.get(i).getVisiable()))
            {
                if (FLAG_KAI_GUAN_1.equals(list_right.get(i).getFlagOn()))
                {
                    moni1.add(list_right.get(i));
                }
                else if (FLAG_KAI_GUAN_2.equals(list_right.get(i).getFlagOn()))
                {
                    moni2.add(list_right.get(i));
                }
                else if (FLAG_KAI_GUAN_3.equals(list_right.get(i).getFlagOn()))
                {
                    moni3.add(list_right.get(i));
                }
                else if (FLAG_KAI_GUAN_4.equals(list_right.get(i).getFlagOn()))
                {
                    moni4.add(list_right.get(i));
                }


            }
        }

        //当前展示1号机
        selectData();

    }

    private void showWarnInfo()
    {
        if (list_alert.size() == 0)
        {
            warnTipIv.setImageResource(R.mipmap.ic_warn_tip);
            warnInfoTv.setVisibility(View.GONE);
        }
        else
        {
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < list_alert.size(); i++) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(list_alert.get(i).getName());
            }
            String result = sb.toString();


            warnTipIv.setImageResource(R.mipmap.ic_warn_tip_a);
            warnInfoTv.setVisibility(View.VISIBLE);
            warnInfoTv.setTextString(result);
            warnInfoTv.startScroll();

        }

    }

    private void selectData()
    {
        switch (numType)
        {
            case 1:
                showKaiGuan(moni1);
                btnTv1.setBackgroundColor(getResources().getColor(R.color.text_btn_select));
                btnTv2.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv3.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv4.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                break;
            case 2:
                showKaiGuan(moni2);
                btnTv1.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv2.setBackgroundColor(getResources().getColor(R.color.text_btn_select));
                btnTv3.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv4.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                break;
            case 3:
                showKaiGuan(moni3);
                btnTv1.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv2.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv3.setBackgroundColor(getResources().getColor(R.color.text_btn_select));
                btnTv4.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                break;
            case 4:
                showKaiGuan(moni4);
                btnTv1.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv2.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv3.setBackgroundColor(getResources().getColor(R.color.text_btn_un_select));
                btnTv4.setBackgroundColor(getResources().getColor(R.color.text_btn_select));
                break;
        }


    }

    private void showKaiGuan(List<BoilersPara> list_data)
    {
        for (BoilersPara para : list_data)
        {
            if ("压力".equals(para.getName()))
            {
                yaliTv.setText(para.getValue());
            }
            else if ("烟道温度".equals(para.getName()))
            {
                ydName.setText(para.getName());
                yanDaoTv.setText(para.getValue().concat(para.getUnit()));
            }
            else if ("温度".equals(para.getName()))
            {
                zqName.setText(para.getName());
                zhengqiTv.setText(para.getValue().concat(para.getUnit()));
            }
            else if ("功率".equals(para.getName()))
            {
                fjName.setText(para.getName());
                fengjiTv.setText(para.getValue().concat(para.getUnit()));
            }
            else if ("风速".equals(para.getName()))
            {
                speedTv.setText(para.getName().concat(": ").concat(para.getValue()).concat(para.getUnit()));
            }
        }
    }

    /**
     * 设置开关量
     *
     */
    private void setOnOffValue(int state, int gy, int cw, int rqyl, int fy, int cgsy, int hy)
    {
        switch (state)
        {
            case 0:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_1);
                break;
            case 1:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_2);
                break;
            case 2:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_3);
                break;
            case 3:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_5);
                break;
            case 4:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_4);
                break;
            case 5:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_7);
                break;
            case 6:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_6);
                break;
            case 7:
                shuiweiIv.setImageResource(R.mipmap.ic_sw_state_8);
                break;
            default:
                break;
        }

        if (gy == 0)
        {
            image1.setImageResource(R.mipmap.ic_tip_off);
        }
        else
        {
            image1.setImageResource(R.mipmap.ic_tip_on);
        }
        if (cw == 0)
        {
            image2.setImageResource(R.mipmap.ic_tip_off);
        }
        else
        {
            image2.setImageResource(R.mipmap.ic_tip_on);
        }
        if (rqyl == 0)
        {
            image3.setImageResource(R.mipmap.ic_tip_off);
        }
        else
        {
            image3.setImageResource(R.mipmap.ic_tip_on);
        }
        if (fy == 0)
        {
            image4.setImageResource(R.mipmap.ic_tip_off);
        }
        else
        {
            image4.setImageResource(R.mipmap.ic_tip_on);
        }

        if (cgsy == 0)
        {
            superWaterIv.setVisibility(View.GONE);
            superWaterTv.setVisibility(View.GONE);
        }
        else
        {
            superWaterIv.setVisibility(View.VISIBLE);
            superWaterTv.setVisibility(View.VISIBLE);
        }

        if (hy == 0)
        {
            huoyanIv.setImageResource(R.mipmap.ic_hy_off);
        }
        else
        {
            huoyanIv.setImageResource(R.mipmap.ic_hy_on);
        }


    }

    private void showStateValue(int yx, int sd, int fj, int sb, int dh, int mh, int rq, int hcs)
    {
        if (yx == 0)
        {
            startBt.setImageResource(R.mipmap.ic_turn_on);
            isPlaying = true;
            toggleGifPlayback();
        }
        else
        {
            isPlaying = false;
            toggleGifPlayback();
            startBt.setImageResource(R.mipmap.ic_turn_off);
        }
        if (fj == 0)
        {
            fengjiIv.setImageResource(R.mipmap.ic_fj_off);
        }
        else
        {
            fengjiIv.setImageResource(R.mipmap.ic_fj_on);
        }
        if (sb == 0)
        {
            shuibengIv.setImageResource(R.mipmap.ic_sb_off);
        }
        else
        {
            shuibengIv.setImageResource(R.mipmap.ic_sb_on);
        }
        if (hcs == 0)
        {
            hcsTv.setVisibility(View.GONE);
        }
        else
        {
            hcsTv.setVisibility(View.VISIBLE);
        }
        if (dh == 0)
        {
            dianhuoIv.setImageResource(R.mipmap.ic_show_unslect);
        }
        else
        {
            dianhuoIv.setImageResource(R.mipmap.ic_show_select);
        }
        if (mh == 0)
        {
            minghuoIv.setImageResource(R.mipmap.ic_show_unslect);
        }
        else
        {
            minghuoIv.setImageResource(R.mipmap.ic_show_select);
        }
        if (rq == 0)
        {
            fazuIv.setImageResource(R.mipmap.ic_show_unslect);
        }
        else
        {
            fazuIv.setImageResource(R.mipmap.ic_show_select);
        }
    }

    public void sendPost(String addr, int value, boolean isAll)
    {

        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                try
                {
                    Token.main(mDevice, apikey);
                } catch (UnsupportedEncodingException e)
                {
                    e.printStackTrace();
                } catch (NoSuchAlgorithmException e)
                {
                    e.printStackTrace();
                } catch (InvalidKeyException e)
                {
                    e.printStackTrace();
                }
                HttpURLConnection connection = null;
                String urlString = "https://iot-api.heclouds.com/thingmodel/set-device-property";
                try
                {
                    URL url = new URL(urlString);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    connection.setRequestProperty("Authorization", Token.TOKEN);
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(15000);
                    connection.setDoOutput(true);

                    HashMap<String, Object> map = new HashMap<>();
                    map.put("product_id", mDevice);
                    map.put("device_name", serialnumber);
                    HashMap<String, Integer> map1 = new HashMap<>();
//                    map1.put("addr", addr);
//                    map1.put("newvalue", value);
                    map1.put(addr, value);
                    map.put("params", map1);
                    JSONObject jsonObject = new JSONObject(map);
                    // 创建JSON数据
                    String jsonInputString = jsonObject.toString();
                    // 发送请求
//                    byte[] input = jsonInputString.getBytes();
//                    DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
//                    wr.write(input);
//                    wr.close();
                    try (DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
                        wr.write(jsonObject.toString().getBytes());
                        wr.flush();
                    }

                    StringBuilder response = new StringBuilder();
                    // 获取响应码
                    int responseCode = connection.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_OK)
                    {
                        System.out.println("POST request successful");
                        InputStream inputStream = connection.getInputStream();
                        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                        String line;
                        while ((line = reader.readLine()) != null)
                        {
                            response.append(line);
                        }
                        try
                        {

                            JSONObject object = new JSONObject(response.toString());
                            if (object.getInt("code") == 0)
                            {
                                if (latch != null)
                                {
                                    latch.countDown();
                                }

                                ispost = false;
                                time = 0;

                                if (!isAll)
                                {
                                    runOnUiThread(new Runnable()
                                    {
                                        @Override
                                        public void run()
                                        {
                                            hideWaitingDialog();
                                            LemonBubble.showRight(BoilerNewDetailActivity.this, "指令发送成功", 1000);
                                        }
                                    });
                                }

                            } else
                            {
                                if (latch != null)
                                {
                                    latch.countDown();
                                }
                                ispost = false;

                                if (!isAll)
                                {
                                    runOnUiThread(new Runnable()
                                    {
                                        @Override
                                        public void run()
                                        {
                                            hideWaitingDialog();
                                            LemonBubble.showError(BoilerNewDetailActivity.this, "操作失败", 1000);
                                        }
                                    });
                                }
                            }
                        } catch (Exception e)
                        {
                            Log.e("newRequestPoint", e.toString());
                        }
                        reader.close();
                        inputStream.close();

                    } else
                    {
                        System.out.println("POST request failed with response code: " + responseCode);
                    }

                } catch (Exception e)
                {
                    e.printStackTrace();
                }finally
                {
                    connection.disconnect();
                }
            }
        }).start();

    }



    private void checkSend(String addr, int value)
    {
        for (int i = 0; i < list_para.size(); i++)
        {
            if (addr.equals("40962"))
            {
                if (list_para.get(i).getAddr_int().equals("4002"))
                {
                    if (list_para.get(i).getValue().equals(String.valueOf(value)))
                    {
//                        success();
                    }
                }
            } else if (addr.equals("S0"))
            {
//                if (list.get(i).getAddr_int().equals("4003"))
//                {
//                    if (list.get(i).getValue().equals(String.valueOf(value)))
//                    {
//                        if ("0".equals(String.valueOf(value)))
//                        {
//                            isPlaying = true;
//                            startBt.setImageResource(R.mipmap.ic_turn_off);
//                        } else
//                        {
//                            isPlaying = false;
//                            startBt.setImageResource(R.mipmap.ic_turn_on);
//                        }
//                        toggleGifPlayback();
//                        success();
//                    }
//                }
                if (numType == 1)
                {
                    if (kaiguan1[7] == value)
                    {
                        if (value == 1)
                        {
                            isPlaying = false;
                            startBt.setImageResource(R.mipmap.ic_turn_off);
                        }
                        else
                        {
                            isPlaying = true;
                            startBt.setImageResource(R.mipmap.ic_turn_on);
                        }
                        toggleGifPlayback();
//                        success();
                    }
                }


            } else if (addr.equals("40964"))
            {
                if (list_para.get(i).getAddr_int().equals("4004"))
                {
                    if (list_para.get(i).getValue().equals(String.valueOf(value)))
                    {
                        //切换按钮文字zzx
//                        success();
                    }

                }
            }
        }
    }

    private void success()
    {
        ispost = false;
        time = 0;
        hideWaitingDialog();

        LemonBubble.showRight(BoilerNewDetailActivity.this, toasttrue, 1000);
        cancelSetTimer();
    }

    @Override
    protected void onPause()
    {
        super.onPause();
        isOnpause = false;
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        isOnpause = true;
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        // 释放资源
        if (gifDrawable != null)
        {
            gifDrawable.stop();
        }

        cancelTimer();
        cancelSetTimer();
        unregisterReceiver(issend);
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.start_bt:
                select = "operation";
                switch (numType)
                {
                    case 1:
                        if (1 == state1[6])
                        {
                            ToastUtil.showToast(BoilerNewDetailActivity.this, "手动模式已打开，无法启动系统");
                            return;
                        }
                        if (0 == state1[7])
                        {
                            title = "您确定要让设备运行么？";
                            msg = "运行后锅炉将会开启运行";
                            action = "我要运行";
                            toasttrue = "运行成功";
                            toastfalse = "运行失败";
                            order = "1";
                        } else
                        {
                            title = "您确定要要让设备待机么？";
                            msg = "待机后设备将不进行操作";
                            action = "我要待机";
                            toasttrue = "待机成功";
                            toastfalse = "待机失败";
                            order = "0";
                        }
                        break;
                    case 2:
                        if (1 == state2[6])
                        {
                            ToastUtil.showToast(BoilerNewDetailActivity.this, "手动模式已打开，无法启动系统");
                            return;
                        }
                        if (0 == state2[7])
                        {
                            title = "您确定要让设备运行么？";
                            msg = "运行后锅炉将会开启运行";
                            action = "我要运行";
                            toasttrue = "运行成功";
                            toastfalse = "运行失败";
                            order = "1";
                        } else
                        {
                            title = "您确定要要让设备待机么？";
                            msg = "待机后设备将不进行操作";
                            action = "我要待机";
                            toasttrue = "待机成功";
                            toastfalse = "待机失败";
                            order = "0";
                        }
                        break;
                    case 3:
                        if (1 == state3[6])
                        {
                            ToastUtil.showToast(BoilerNewDetailActivity.this, "手动模式已打开，无法启动系统");
                            return;
                        }
                        if (0 == state3[7])
                        {
                            title = "您确定要让设备运行么？";
                            msg = "运行后锅炉将会开启运行";
                            action = "我要运行";
                            toasttrue = "运行成功";
                            toastfalse = "运行失败";
                            order = "1";
                        } else
                        {
                            title = "您确定要要让设备待机么？";
                            msg = "待机后设备将不进行操作";
                            action = "我要待机";
                            toasttrue = "待机成功";
                            toastfalse = "待机失败";
                            order = "0";
                        }
                        break;
                    case 4:
                        if (1 == state4[6])
                        {
                            ToastUtil.showToast(BoilerNewDetailActivity.this, "手动模式已打开，无法启动系统");
                            return;
                        }
                        if (0 == state4[7])
                        {
                            title = "您确定要让设备运行么？";
                            msg = "运行后锅炉将会开启运行";
                            action = "我要运行";
                            toasttrue = "运行成功";
                            toastfalse = "运行失败";
                            order = "1";
                        } else
                        {
                            title = "您确定要要让设备待机么？";
                            msg = "待机后设备将不进行操作";
                            action = "我要待机";
                            toasttrue = "待机成功";
                            toastfalse = "待机失败";
                            order = "0";
                        }
                        break;
                    default:
                        break;
                }

                ispost = true;
                getHellow(title, msg, action, toasttrue, toastfalse, select, order);

                break;
            case R.id.set_button:
                Intent setIntent = new Intent(BoilerNewDetailActivity.this, BoilerSettingActivity.class);
                setIntent.putExtra("right_list", list_para);
                setIntent.putExtra("oid", mDevice);
                setIntent.putExtra("apikey", apikey);
                setIntent.putExtra("serialnumber", serialnumber);
                startActivity(setIntent);
                break;
            case R.id.sd_button:
                select = "shoudong";
                if ("1".equals(MyApplication.sp.Getfaconstate()))
                {
                    ToastUtil.showToast(BoilerNewDetailActivity.this, "运行已开启，手动模式不可打开");
                    return;
                }
//                if ("0".equals(MyApplication.sp.Getisshoudong()))
//                {
//                    title = "您确定要手动么？";
//                    msg = "手动后您将可以控制锅炉";
//                    action = "我要手动";
//                    toasttrue = "手动成功";
//                    toastfalse = "手动失败";
//                    order = "255";
//                } else
//                {
//                    title = "您确定要关闭手动么？";
//                    msg = "关闭后您将不可以控制锅炉";
//                    action = "我要关闭";
//                    toasttrue = "关闭成功";
//                    toastfalse = "关闭失败";
//                    order = "0";
//                }
//                ispost = true;
//                getHellow(title, msg, action, toasttrue, toastfalse, select, order);
                break;
            case R.id.first_text:
                numType = 1;
                selectData();
                showOnOff();
                break;
            case R.id.two_text:
                numType = 2;
                selectData();
                showOnOff();
                break;
            case R.id.three_text:
                numType = 3;
                selectData();
                showOnOff();
                break;
            case R.id.four_text:
                numType = 4;
                selectData();
                showOnOff();
                break;
            case R.id.start_text:
                allStartOrStop(true);
                break;
            case R.id.stop_text:
                allStartOrStop(false);
                break;
            default:
                break;
        }
    }

    private void allStartOrStop(boolean isStart)
    {
        runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                showLoadingDialog();
            }
        });

        latch = new CountDownLatch(4);
        if (isStart)
        {
            sendPost("S0", 1, true);
            sendPost("S1", 1, true);
            sendPost("S2", 1, true);
            sendPost("S3", 1, true);
        }
        else
        {
            sendPost("S0", 0, true);
            sendPost("S1", 0, true);
            sendPost("S2", 0, true);
            sendPost("S3", 0, true);
        }

        new Thread(() -> {
            try {
                if (!latch.await(10, TimeUnit.SECONDS)) {
                    Log.w("Net", "请求超时未全部完成");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                runOnUiThread(() -> {
                    hideWaitingDialog();
                    LemonBubble.showRight(BoilerNewDetailActivity.this, "指令发送成功", 1000);
                    // ✅ 仅当4个全部完成（或超时）才隐藏

                });
            }
        }).start();
    }


    //开关机运行指令
    private void getHellow(String title, String msg, final String action, final String toasttrue,
                           final String toastfalse, final String select, final String order)
    {
        LemonHello.getInformationHello(title, msg)
                .addAction(new LemonHelloAction("取消", new LemonHelloActionDelegate()
                {
                    @Override
                    public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo,
                                        LemonHelloAction helloAction)
                    {
                        helloView.hide();
                        ispost = false;
                    }
                }))
                .addAction(new LemonHelloAction(action, Color.RED, new LemonHelloActionDelegate()
                {
                    @Override
                    public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo,
                                        LemonHelloAction helloAction)
                    {
                        helloView.hide();

                        if (select.equals("operation"))
                        {
                            //设备运行
                            postOperation("run", order);
                        } else
                        {
                            //手动模式
                            postOperation("hand", order);
                        }
                    }
                }))
                .show(this);
    }


    private void postOperation(String function, String order)
    {
        showWaitingCmdDialog();

        if ("run".equals(function))
        {
            if (numType == 1)
            {
                sendPost("S0", Integer.parseInt(order), false);
            }
            else if (numType == 2)
            {
                sendPost("S1", Integer.parseInt(order), false);
            }
            else if (numType == 3)
            {
                sendPost("S2", Integer.parseInt(order), false);
            }
            else if (numType == 4)
            {
                sendPost("S3", Integer.parseInt(order), false);
            }
//            sendPost(40963, Integer.parseInt(order));
        } else if ("hand".equals(function))
        {
//            sendPost("40964", Integer.parseInt(order), false);
        }

    }
}
