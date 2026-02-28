package com.lihao.junengproject.Util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;


public class BrocastReceiverUtil
{
    public static final String BOILER_MESSAGE = "com.botongglcontroller.BroadcastReceiver";

    private static LocalBroadcastManager localBroadcastManager;

    public static void registerReceiver(Context context, BroadcastReceiver receiver)
    {
        localBroadcastManager = LocalBroadcastManager.getInstance(context);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BOILER_MESSAGE);
        //注册本地接收器
        localBroadcastManager.registerReceiver(receiver,intentFilter);
    }

    public static void unRegisterReceiver(BroadcastReceiver receiver)
    {
        localBroadcastManager.unregisterReceiver(receiver);
    }

    public static LocalBroadcastManager getLocalBroadcastManager(Context context)
    {
        if (localBroadcastManager != null)
        {
            return localBroadcastManager;
        }
        else
        {
            localBroadcastManager = LocalBroadcastManager.getInstance(context);
            return localBroadcastManager;
        }
    }
}
