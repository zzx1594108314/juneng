package com.lihao.junengproject.Activity;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Service.Downloadservice;
import com.lihao.junengproject.Util.Intents;
import com.lihao.junengproject.Util.ToastUtils;
import com.wby.utility.ToastUtil;

import net.lemonsoft.lemonhello.LemonHelloAction;
import net.lemonsoft.lemonhello.LemonHelloInfo;
import net.lemonsoft.lemonhello.LemonHelloView;
import net.lemonsoft.lemonhello.interfaces.LemonHelloActionDelegate;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PageActivity extends BaseActivity
{
    private String TAG = "PageActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    private String[] permissions = new String[]{Manifest.permission.CALL_PHONE,
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.INTERNET, Manifest.permission.READ_PHONE_STATE};

    private List<String> mPermissionList = new ArrayList<>();

    private final int mRequestCode = 100;//权限请求码

    private static float fnow, fmax;

    private ProgressDialog progress;

    private TextView tv_welcome_getversionname;

    private String vname;

    private boolean isBindService;

    private ServiceConnection conn = new ServiceConnection()
    { //通过ServiceConnection间接可以拿到某项服务对象

        @Override
        public void onServiceConnected(ComponentName name, IBinder service)
        {
            Downloadservice.DownloadBinder binder = (Downloadservice.DownloadBinder) service;
            Downloadservice downloadServise = binder.getService();

            //接口回调，下载进度
            downloadServise.setOnProgressListener(new Downloadservice.OnProgressListener()
            {
                @Override
                public void onProgress(int fraction, int max)
                {
                    fnow = (float) fraction / 1024 / 1024;
                    fmax = (float) max / 1024 / 1024;
                    progress.setProgress(fraction);
                    progress.setMax(max);
                    progress.setProgressNumberFormat(String.format("%.2fM/%.2fM", fnow, fmax));
                    //判断是否真的下载完成进行安装了，以及是否注册绑定过服务
                    if (fraction == max && isBindService)
                    {
                        // fnow=max/1024/1024;
                        // progress.setProgress(max);
                        progress.dismiss();
//                        unbindService(conn);
                        isBindService = false;
                    }
                }
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name)
        {

        }
    };

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_page;
    }

    @Override
    public void initView()
    {
        tv_welcome_getversionname = (TextView) findViewById(R.id.tv_welcome_getversionname);
        vname = getversionname();
        tv_welcome_getversionname.setText("版本号：" + vname);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,  // 隐藏状态栏
                WindowManager.LayoutParams.FLAG_FULLSCREEN   // 应用到窗口
        );

    }

    @Override
    public void initData()
    {
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);

        if (Build.VERSION.SDK_INT >= 23)
        {
            initPermission();
        }

    }

    @Override
    public void initListener()
    {

    }

    private void initProgressBar()
    {
        progress = new ProgressDialog(this);
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setProgress(1);
        progress.setTitle("正在下载……");
        progress.setCancelable(false);
        progress.setCanceledOnTouchOutside(false);
        progress.show();
    }

    private void downLoadCs(String url)
    {  //下载调用
        initProgressBar();
        removeOldApk();
        Intent intent = new Intent(this, Downloadservice.class);
        intent.putExtra(Downloadservice.BUNDLE_KEY_DOWNLOAD_URL, url);
        isBindService = bindService(intent, conn, BIND_AUTO_CREATE); //绑定服务即开始下载 调用onBind()
    }

    /**
     * 删除上次更新存储在本地的apk
     */
    private void removeOldApk()
    {
        //获取老ＡＰＫ的存储路径
        String f = getExternalFilesDir("juneng/") + "/juneng.apk";
        File fileName = new File(f);
        if (fileName != null && fileName.exists() && fileName.isFile())
        {
            fileName.delete();
        }
    }

    //4、权限判断和申请
    private void initPermission()
    {
        mPermissionList.clear();//清空已经允许的没有通过的权限
        //逐个判断是否还有未通过的权限
        for (int i = 0; i < permissions.length; i++)
        {
            if (ContextCompat.checkSelfPermission(this, permissions[i]) !=
                    PackageManager.PERMISSION_GRANTED)
            {
                mPermissionList.add(permissions[i]);//添加还未授予的权限到mPermissionList中
            }
        }
        //申请权限
        if (mPermissionList.size() > 0)
        {
            //有权限没有通过，需要申请
            ActivityCompat.requestPermissions(this, permissions, mRequestCode);
        } else
        {
            update();
        }
    }

    /**
     * 查询更新
     */
    private void update()
    {
        new Thread()
        {
            @Override
            public void run()
            {

                runOnUiThread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        SystemClock.sleep(1000);
                        getversion();
                    }
                });
            }
        }.start();
    }

    /**
     * 获取版本
     */
    private void getversion()
    {
        try
        {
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
                    Log.i("版本", response);
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            final JSONObject ob = object.getJSONObject("data");
                            if (Integer.parseInt(ob.getString("version")) > getversioncode())
                            {
                                String info = ob.getString("title");

                                LemonHelloInfo info1 = new LemonHelloInfo()
                                        .setTitle("软件更新")
                                        .setContent(info)
                                        .addAction(new LemonHelloAction("暂不更新", Color.RED,
                                                new LemonHelloActionDelegate()
                                        {
                                            @Override
                                            public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo,
                                                                LemonHelloAction helloAction)
                                            {
                                                helloView.hide();
                                                checkLogin();
                                            }
                                        }))
                                        .addAction(new LemonHelloAction("更新", new LemonHelloActionDelegate()
                                        {
                                            @Override
                                            public void onClick(LemonHelloView helloView, LemonHelloInfo helloInfo,
                                                                LemonHelloAction helloAction)
                                            {
                                                helloView.hide();
                                                try
                                                {
                                                    downLoadCs(ob.getString("url"));
                                                } catch (Exception ex)
                                                {

                                                }
                                            }
                                        }));


                                info1.show(PageActivity.this);
                                info1.setContentView();
                            } else
                            {
                                checkLogin();
                            }

                        } else
                        {
                            ToastUtil.showToast(getApplicationContext(), "服务器异常");
                        }

                    } catch (JSONException e)
                    {
                        e.printStackTrace();
                        ToastUtil.showToast(getApplicationContext(), "检查更新失败,请稍后再试");
                    }
                }

                @Override
                public void onFailure(int errorCode, String errorMessage)
                {
                    ToastUtil.showToast(getApplicationContext(), "网络异常");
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

    private String getversionname()
    {
        PackageManager pm = getPackageManager();
        try
        {
            PackageInfo packageInfo = pm.getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName;

        } catch (PackageManager.NameNotFoundException e)
        {
            e.printStackTrace();
        }
        return null;
    }

    private int getversioncode()
    {
        PackageManager pm = getPackageManager();
        try
        {
            PackageInfo packageInfo = pm.getPackageInfo(getPackageName(), 0);
            return packageInfo.versionCode;

        } catch (PackageManager.NameNotFoundException e)
        {
            e.printStackTrace();
        }
        return 2;
    }

    private void checkLogin()
    {
        if (TextUtils.isEmpty(MyApplication.sp.GetPwd()))
        {
            Intent intent = new Intent(PageActivity.this,
                    LoginActivity.class);
            startActivity(intent);
            finish();
        } else
        {
            login();
        }
    }

    private void login()
    {
        try
        {
            Map<String, String> params = new HashMap<>();

            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("username", MyApplication.sp.GetMobile());
            params.put("password", MyApplication.sp.GetPwd());
            httpExecutor.postFormAsync(Api.Login, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            JSONObject ob = object.getJSONObject("data");
                            MyApplication.sp.setIdentity(ob.getString("identity"));
                            MyApplication.sp.setId(ob.getString("id"));

                            Intents.getIntents().Intent(PageActivity.this, HomeActivity.class);
                        } else
                        {
                            Intent intent = new Intent(PageActivity.this,
                                    LoginActivity.class);
                            startActivity(intent);
                            ToastUtil.showToast(getApplicationContext(), "自动登录失败");
                        }
                        finish();

                    } catch (JSONException e)
                    {
                        e.printStackTrace();
                        ToastUtil.showToast(getApplicationContext(), "登录失败,请稍后再试");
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

        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults)
    {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean hasPermissionDismiss = false;//有权限没有通过
        if (mRequestCode == requestCode)
        {
            for (int i = 0; i < grantResults.length; i++)
            {
                if (grantResults[i] == -1)
                {
                    hasPermissionDismiss = true;
                    break;
                }
            }
        }

        if (hasPermissionDismiss)
        {
            ToastUtils.s(this, "权限未获取");
            finish();
        } else
        {
            update();
        }
    }

    @Override
    public void onBackPressed()
    {
        super.onBackPressed();
        finish();
    }
}
