package com.lihao.junengproject.Activity;

import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Service.Downloadservice;
import com.lihao.junengproject.Util.Intents;

import net.lemonsoft.lemonbubble.LemonBubble;
import net.lemonsoft.lemonbubble.enums.LemonBubbleLayoutStyle;
import net.lemonsoft.lemonbubble.enums.LemonBubbleLocationStyle;
import net.lemonsoft.lemonhello.LemonHello;
import net.lemonsoft.lemonhello.LemonHelloAction;
import net.lemonsoft.lemonhello.LemonHelloInfo;
import net.lemonsoft.lemonhello.LemonHelloView;
import net.lemonsoft.lemonhello.interfaces.LemonHelloActionDelegate;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MyActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "MyActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    static String verName;
    private static float fnow, fmax;

    private RelativeLayout mTelephone, mPwd, Version;

    private ImageView bactIv;

    private Button mExit;
    private TextView mVersion;
    private ProgressDialog progress;
    private boolean isBindService;
    private ServiceConnection conn = new ServiceConnection() { //通过ServiceConnection间接可以拿到某项服务对象

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Downloadservice.DownloadBinder binder = (Downloadservice.DownloadBinder) service;
            Downloadservice downloadServise = binder.getService();

            //接口回调，下载进度
            downloadServise.setOnProgressListener(new Downloadservice.OnProgressListener() {
                @Override
                public void onProgress(int fraction, int max) {
                    fnow = (float) fraction / 1024 / 1024;
                    fmax = (float) max / 1024 / 1024;
                    progress.setProgress(fraction);
                    progress.setMax(max);
                    progress.setProgressNumberFormat(String.format("%.2fM/%.2fM", fnow, fmax));
                    //判断是否真的下载完成进行安装了，以及是否注册绑定过服务
                    if (fraction == max && isBindService) {
                        // fnow=max/1024/1024;
                        // progress.setProgress(max);
                        progress.dismiss();
                        isBindService = false;
                    }
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {

        }
    };

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_my;
    }

    @Override
    public void initView()
    {
        mTelephone = findViewById(R.id.ll_telephone);
        Version = findViewById(R.id.ll_version);
        mPwd = findViewById(R.id.ll_pwd);
        mExit = findViewById(R.id.btn_exit);
        mVersion = findViewById(R.id.tv_version);
        bactIv = findViewById(R.id.img_back);

        mVersion.setText("当前版本：" + getVerName(this));
    }

    @Override
    public void initData()
    {
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);
    }

    @Override
    public void initListener()
    {
        mTelephone.setOnClickListener(this);
        mPwd.setOnClickListener(this);
        mExit.setOnClickListener(this);
        mVersion.setOnClickListener(this);
        bactIv.setOnClickListener(this);
    }

    @Override
    public void onBackPressed()
    {
//        super.onBackPressed();
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    //获取版本号
    public static String getVerName(Context context) {
        verName = "";
        PackageManager pm = context.getPackageManager();
        try {
            PackageInfo packageInfo = pm.getPackageInfo(context.getPackageName(), 0);
            verName = packageInfo.versionName;

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return verName;
    }

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.img_back:
                finish();
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                break;
            case R.id.ll_telephone:
                Intents.getIntents().Intent(this, AlertteltphonenumOneActivity.class);
                break;
            case R.id.ll_pwd:
                Intents.getIntents().Intent(this, AlertpwdActivity.class);
                break;
            case R.id.tv_version:
                getVersion();
                break;
            case R.id.btn_exit:
                exit();
                break;
            default:
                break;
        }
    }

    private void exit()
    {
        LemonHello.getInformationHello("您确定要注销吗？", "注销登录后您将无法查看到当前用户的锅炉信息。")
                .addAction(new LemonHelloAction("取消", new LemonHelloActionDelegate() {
                    @Override
                    public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo, LemonHelloAction helloAction) {
                        helloView.hide();
                    }
                }))
                .addAction(new LemonHelloAction("我要注销", Color.RED, new LemonHelloActionDelegate() {
                    @Override
                    public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo, LemonHelloAction helloAction) {
                        helloView.hide();
//                                     提示框使用了LemonBubble，请您参考：https://github.com/1em0nsOft/LemonBubble4Android
                        LemonBubble.getRoundProgressBubbleInfo()
                                .setLocationStyle(LemonBubbleLocationStyle.BOTTOM)
                                .setLayoutStyle(LemonBubbleLayoutStyle.ICON_LEFT_TITLE_RIGHT)
                                .setBubbleSize(200, 50)
                                .setProportionOfDeviation(0.1f)
                                .setTitle("正在请求服务器...")
                                .show(MyActivity.this);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                LemonBubble.showRight(MyActivity.this, "注销成功，欢迎您下次登录", 1000);
                                LemonBubble.hide();
                                MyApplication.sp.clearPwd();
                                Intents.getIntents().Intent(MyActivity.this, LoginActivity.class);
                                finish();

                            }
                        }, 1500);

                    }

                }

                ))
                .show(MyActivity.this);
    }

    private void getVersion() {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("Platform", "JUNENG");
            httpExecutor.postFormAsync(Api.GetVersion, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0")) {
                            final JSONObject ob = object.getJSONObject("data");
                            if (Integer.parseInt(ob.getString("version")) > getversioncode()) {

                                String info = ob.getString("title");
                                LemonHelloInfo info1 = new LemonHelloInfo()
                                        .setTitle("软件更新")
                                        .setContent(info)
                                        .addAction(new LemonHelloAction("暂不更新", Color.RED, new LemonHelloActionDelegate() {
                                            @Override
                                            public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo, LemonHelloAction helloAction) {
                                                helloView.hide();
                                            }
                                        }))
                                        .addAction(new LemonHelloAction("更新", new LemonHelloActionDelegate() {
                                            @Override
                                            public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo, LemonHelloAction helloAction) {
                                                helloView.hide();

                                                try {
                                                    downLoadCs(ob.getString("url"));

                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }

                                            }
                                        }));
                                info1.show(MyActivity.this);
                                info1.setContentView();
                            } else {
                                LemonBubble.showRight(MyActivity.this, "已经是最新版本！", 2000);
                            }

                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(int errorCode, String errorMessage)
                {

                }

                @Override
                public void onProgress(long bytesWritten, long totalBytes)
                {

                }
            }, TAG);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private int getversioncode()
    {
        PackageManager pm = getPackageManager();
        try {
            PackageInfo packageInfo = pm.getPackageInfo(getPackageName(), 0);
            return packageInfo.versionCode;

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return 2;
    }

    private void initProgressBar() {
        progress = new ProgressDialog(this);
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setProgress(1);
        progress.setTitle("正在下载……");
        progress.setCancelable(false);
        progress.setCanceledOnTouchOutside(false);
        progress.show();
    }

    private void downLoadCs(String url) {  //下载调用
        initProgressBar();
        removeOldApk();
        Intent intent = new Intent(this, Downloadservice.class);
        intent.putExtra(Downloadservice.BUNDLE_KEY_DOWNLOAD_URL, url);
        isBindService = bindService(intent, conn, BIND_AUTO_CREATE); //绑定服务即开始下载 调用onBind()
    }

    /**
     * 删除上次更新存储在本地的apk
     */
    private void removeOldApk() {
        //获取老ＡＰＫ的存储路径
        String f = getExternalFilesDir("botong/") + "/botong.apk";
        File fileName = new File(f);
        if (fileName != null && fileName.exists() && fileName.isFile()) {
            fileName.delete();
        }
    }
}
