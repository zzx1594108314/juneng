package com.lihao.junengproject.Activity;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.GridView;
import android.widget.ImageView;

import com.lihao.junengproject.Bean.BoilersPara;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.BrocastReceiverUtil;
import com.lihao.junengproject.Util.Token;
import com.lihao.junengproject.adapter.SetDataAdapter;

import net.lemonsoft.lemonbubble.LemonBubble;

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
import java.util.Timer;
import java.util.TimerTask;

public class BoilerSettingActivity extends BaseActivity implements View.OnClickListener, SetDataAdapter.SendPointLister
{
    private ImageView backIv;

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

    private String ismqtt = "0";

    private Timer timer;

    private int time = 0;

    //主机数量
    private String boilerCount;

    private List<BoilersPara> list_para = new ArrayList<>();

    private MyDReceiver receiver;

    private SetDataAdapter adapter;

    private GridView gridView;

    //开关
    private List<BoilersPara> list_bool = new ArrayList<>();

    //可修改参数
    private List<BoilersPara> list_analog = new ArrayList<>();

    @Override
    public void sendChange(int addr, float value, String addrStr)
    {
        sendPost(addr, value, addrStr);
    }

    private class MyDReceiver extends BroadcastReceiver
    {
        @Override
        public void onReceive(Context context, Intent intent)
        {
            if (intent != null)
            {
                mDevice = intent.getStringExtra("oid");
                apikey = intent.getStringExtra("apikey");
                serialnumber = intent.getStringExtra("serialnumber");
                list_para = (List<BoilersPara>) intent.getSerializableExtra("right_list");
                getData();
                if (adapter != null)
                {
                    adapter.setData(list_bool, mDevice, ismqtt, apikey, serialnumber);
                }
            }
        }
    }

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_boiler_set;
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
    }

    @Override
    public void initData()
    {
        receiver = new MyDReceiver();
        Intent intent = getIntent();
        if (intent != null)
        {
            serialnumber = intent.getStringExtra("serialnumber");
            mDevice = intent.getStringExtra("oid");
            apikey = intent.getStringExtra("apikey");
            list_para = (List<BoilersPara>) intent.getSerializableExtra("right_list");
        }

        BrocastReceiverUtil.registerReceiver(this, receiver);

        gridView = findViewById(R.id.gridview);
        adapter = new SetDataAdapter(this, this);
        gridView.setAdapter(adapter);

        if (list_para != null)
        {
            getData();
            adapter.setData(list_bool, mDevice, ismqtt, serialnumber, apikey);

        }
    }

    @Override
    public void initListener()
    {
        backIv.setOnClickListener(this);
    }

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

    private void getData()
    {
        list_bool.clear();
        list_analog.clear();
        for (int i = 0; i < list_para.size(); i++)
        {
            if (list_para.get(i).getKind().equals("4") && list_para.get(i).getVisiable().equals("1"))
            {
//                if (MyApplication.sp.Getisshoudong().equals("0"))
//                {
//                    if (hexToInt(paraList.get(i).getAddr_int()) < 16386)
//                    {
//                        list_bool.add(paraList.get(i));
//                    }
//                } else
//                {
//                    if (hexToInt(paraList.get(i).getAddr_int()) < 16386 || hexToInt(paraList.get(i).getAddr_int()) > 16388)
//                    {
//                        list_bool.add(paraList.get(i));
//                    }
//                }
            } else if (list_para.get(i).getKind().equals("3") && list_para.get(i).getVisiable().equals("1"))
            {
                list_analog.add(list_para.get(i));
            }
        }
        list_bool.addAll(list_analog);
    }

    public void sendPost(int addr, float value, String addrStr)
    {
        showWaitingCmdDialog();
//        Intent intent = new Intent("com.broadcast.issend");
//        intent.putExtra("issend", false);
//        getContext().sendBroadcast(intent);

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

                String urlString = "https://iot-api.heclouds.com/thingmodel/set-device-property";
                try
                {
                    URL url = new URL(urlString);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    connection.setRequestProperty("Authorization", Token.TOKEN);
                    connection.setDoOutput(true);

                    HashMap<String, Object> map = new HashMap<>();
                    map.put("product_id", mDevice);
                    map.put("device_name", serialnumber);
                    HashMap<String, Float> map1 = new HashMap<>();
//                    map1.put("addr", addr);
//                    map1.put("newvalue", value);
                    map1.put(addrStr, value);
                    map.put("params", map1);
                    JSONObject jsonObject = new JSONObject(map);
                    // 创建JSON数据
                    String jsonInputString = jsonObject.toString();
                    // 发送请求
                    byte[] input = jsonInputString.getBytes();
                    DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
                    wr.write(input);
                    wr.close();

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
                                cancelTimer();
                                timer = new Timer();
                                TimerTask task = new TimerTask()
                                {
                                    @Override
                                    public void run()
                                    {
                                        time++;
                                        if (time > 8)
                                        {
                                            Intent intent = new Intent("com.broadcast.issend");
                                            intent.putExtra("issend", false);
                                            sendBroadcast(intent);
                                            adapter.setIsRun(true);
                                            time = 0;
                                            cancelTimer();

                                            runOnUiThread(new Runnable()
                                            {
                                                @Override
                                                public void run()
                                                {
                                                    hideWaitingDialog();
                                                    LemonBubble.showError(BoilerSettingActivity.this, "操作失败", 1000);
                                                }
                                            });
                                        }
                                        else
                                        {
                                            checkSend(addr, value, addrStr);
                                        }

                                    }
                                };
                                timer.schedule(task, 0, 3000);

//                                checkSend(addr, value, addrStr);
                            }
                            else
                            {
                                Intent intent = new Intent("com.broadcast.issend");
                                intent.putExtra("issend", false);
                                sendBroadcast(intent);
                                adapter.setIsRun(true);
                                runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        hideWaitingDialog();
                                        LemonBubble.showError(BoilerSettingActivity.this, "操作失败", 1000);
                                    }
                                });

                            }

                        } catch (Exception e)
                        {
                            Log.e("newRequestPoint", e.toString());
                        }
                        reader.close();
                        inputStream.close();

                    } else
                    {
                        Intent intent = new Intent("com.broadcast.issend");
                        intent.putExtra("issend", false);
                        sendBroadcast(intent);
                        adapter.setIsRun(true);
                        System.out.println("POST request failed with response code: " + responseCode);
                    }
                    connection.disconnect();
                } catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }).start();

    }

    private void cancelTimer()
    {
        if (timer != null)
        {
            timer.cancel();
        }
    }

    private void checkSend(int addr, float value, String addrStr)
    {
        Intent intent = new Intent("com.broadcast.issend");
        intent.putExtra("issend", false);
        sendBroadcast(intent);
        adapter.setIsRun(true);
        for (int i = 0; i < list_bool.size(); i++)
        {
            if (list_bool.get(i).getAddr().equals(addrStr))
            {
                if (list_bool.get(i).getValue().equals(String.valueOf(value)))
                {
                    time = 0;
                    runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            hideWaitingDialog();
                            LemonBubble.showRight(BoilerSettingActivity.this, "修改成功", 1000);
                        }
                    });

                    cancelTimer();
                }
            }
        }
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        BrocastReceiverUtil.unRegisterReceiver(receiver);
    }
}
