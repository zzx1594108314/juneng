package com.lihao.junengproject.Okhttp;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class OkHttpManager
{
    private static final String TAG = "OkHttpManager";

    // 单例实例
    private static volatile OkHttpManager instance;

    // OkHttp 客户端
    private OkHttpClient mOkHttpClient;

    // 超时时间
    private static final int CONNECT_TIMEOUT = 30;  // 连接超时（秒）
    private static final int READ_TIMEOUT = 30;     // 读取超时（秒）
    private static final int WRITE_TIMEOUT = 30;    // 写入超时（秒）

    // 上下文
    private Context mContext;

    // 私有构造方法
    private OkHttpManager(Context context) {
        this.mContext = context.getApplicationContext();
        initOkHttpClient();
    }

    /**
     * 获取单例实例
     */
    public static OkHttpManager getInstance(Context context) {
        if (instance == null) {
            synchronized (OkHttpManager.class) {
                if (instance == null) {
                    instance = new OkHttpManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * 初始化 OkHttp 客户端
     */
    private void initOkHttpClient() {
        // 创建日志拦截器
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(message -> {
            if (!TextUtils.isEmpty(message)) {
                Log.d(TAG, message);
            }
        });
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // 创建 OkHttp 客户端
        mOkHttpClient = new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)  // 添加日志拦截器
                .retryOnConnectionFailure(true)      // 自动重试
                .build();
    }

    /**
     * 获取 OkHttp 客户端
     */
    public OkHttpClient getOkHttpClient() {
        return mOkHttpClient;
    }

    /**
     * 重新配置客户端
     */
    public void reconfigureClient(long connectTimeout, long readTimeout, long writeTimeout) {
        mOkHttpClient = mOkHttpClient.newBuilder()
                .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .writeTimeout(writeTimeout, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 取消所有请求
     */
    public void cancelAllRequests() {
        if (mOkHttpClient != null) {
            mOkHttpClient.dispatcher().cancelAll();
        }
    }

    /**
     * 取消指定标签的请求
     */
    public void cancelRequestsWithTag(Object tag) {
        if (mOkHttpClient != null && tag != null) {
            for (Call call : mOkHttpClient.dispatcher().queuedCalls()) {
                if (tag.equals(call.request().tag())) {
                    call.cancel();
                }
            }
            for (Call call : mOkHttpClient.dispatcher().runningCalls()) {
                if (tag.equals(call.request().tag())) {
                    call.cancel();
                }
            }
        }
    }
}
