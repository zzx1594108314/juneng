package com.lihao.junengproject;

import android.app.Activity;
import android.app.Application;
import android.content.Context;

import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.Util.FinalHttpLog;
import com.lihao.junengproject.Util.SharedPreferencesUtil;
import com.wby.EEApplication;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class MyApplication extends Application
{

    public ExecutorService networkPool = Executors.newFixedThreadPool(4);
    public ExecutorService coordPool = Executors.newSingleThreadExecutor();
    public static SharedPreferencesUtil sp;
    public static Boolean isconnect = false;
    private static MyApplication mAppApplication;
    private static Context context;
    private List<Activity> oList;//用于存放所有启动的Activity的集合

    public static Context getContext() {
        return context;
    }

    @Override
    public void onCreate()
    {
        super.onCreate();

        oList = new ArrayList<Activity>();
        mAppApplication = this;
        sp = new SharedPreferencesUtil(this);

        OkHttpManager.getInstance(this);

        context = getApplicationContext();
    }
}
