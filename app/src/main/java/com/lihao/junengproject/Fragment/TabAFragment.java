package com.lihao.junengproject.Fragment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;


import com.lihao.junengproject.Bean.BoilersPara;
import com.lihao.junengproject.MyApplication;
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
import java.io.Serializable;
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

public class TabAFragment extends BaseTabFragment implements SetDataAdapter.SendPointLister
{
    private static final String ARG_SHOW_LIST = "list";

    private static final String ARG_SHOW_DEVICE = "device";

    private static final String ARG_SHOW_APIKEY = "apikey";

    private static final String ARG_SHOW_PRODUCTID = "serialnumber";

    private MyDReceiver receiver;

    private SetDataAdapter adapter;

    private String mDevice;

    private String apikey;

    private String serialnumber;

    /**
     * 0:老平台 1：新平台
     */
    private String ismqtt = "0";

    private Timer timer;

    private int time = 0;

    private static TabAFragment fragment;

    private GridView gridView;

    private List<BoilersPara> paraList = new ArrayList<>();

    //开关
    private List<BoilersPara> list_bool = new ArrayList<>();

    //可修改参数
    private List<BoilersPara> list_analog = new ArrayList<>();

    public TabAFragment()
    {
    }

    public static TabAFragment newInstance()
    {
        fragment = new TabAFragment();
        return fragment;
    }

    public static TabAFragment getInstance(List<BoilersPara> paras, String device, String apikey, String serialnumber)
    {
        fragment = new TabAFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SHOW_LIST, (Serializable) paras);
        args.putString(ARG_SHOW_DEVICE, device);
        args.putString(ARG_SHOW_APIKEY, apikey);
        args.putString(ARG_SHOW_PRODUCTID, serialnumber);
        fragment.setArguments(args);
        return fragment;
    }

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
                paraList = (List<BoilersPara>) intent.getSerializableExtra("right_list");
                getData();
                if (adapter != null)
                {
                    adapter.setData(list_bool, mDevice, ismqtt, apikey, serialnumber);
                }
            }
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        if (getArguments() != null)
        {
            paraList = (List<BoilersPara>) getArguments().getSerializable(ARG_SHOW_LIST);
            mDevice = getArguments().getString(ARG_SHOW_DEVICE);
            apikey = getArguments().getString(ARG_SHOW_APIKEY);
            serialnumber = getArguments().getString(ARG_SHOW_PRODUCTID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_a_boiler, container, false);
        receiver = new MyDReceiver();
        initView(view);

        return view;
    }

    private void initView(View view)
    {
        gridView = view.findViewById(R.id.gridview);
        adapter = new SetDataAdapter(getContext(), this);
        gridView.setAdapter(adapter);
        if (paraList != null)
        {
//            showLoadingDialog();
            getData();
//            hideLoadingDialog();
            adapter.setData(list_bool, mDevice, ismqtt, serialnumber, apikey);

        }
    }

    private void getData()
    {
        list_bool.clear();
        list_analog.clear();
        for (int i = 0; i < paraList.size(); i++)
        {
            if (paraList.get(i).getKind().equals("4") && paraList.get(i).getVisiable().equals("1"))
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
            } else if (paraList.get(i).getKind().equals("3") && paraList.get(i).getVisiable().equals("1"))
            {
                list_analog.add(paraList.get(i));
            }
        }
        list_bool.addAll(list_analog);
    }

    //16to10
    private int hexToInt(String hex)
    {
        int dec = Integer.parseInt(hex, 16);
        return dec;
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
                                            getActivity().sendBroadcast(intent);
                                            adapter.setIsRun(true);
                                            time = 0;
                                            cancelTimer();
                                            getActivity().runOnUiThread(new Runnable()
                                            {
                                                @Override
                                                public void run()
                                                {
                                                    hideWaitingDialog();
                                                    LemonBubble.showError(getContext(), "操作失败", 1000);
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
                                getContext().sendBroadcast(intent);
                                adapter.setIsRun(true);
                                getActivity().runOnUiThread(new Runnable()
                                {
                                    @Override
                                    public void run()
                                    {
                                        hideWaitingDialog();
                                        LemonBubble.showError(getContext(), "操作失败", 1000);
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
                        getContext().sendBroadcast(intent);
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
        getActivity().sendBroadcast(intent);
        adapter.setIsRun(true);
        for (int i = 0; i < list_bool.size(); i++)
        {
            if (list_bool.get(i).getAddr().equals(addrStr))
            {
                if (list_bool.get(i).getValue().equals(String.valueOf(value)))
                {
                    time = 0;
                    getActivity().runOnUiThread(new Runnable()
                    {
                        @Override
                        public void run()
                        {
                            hideWaitingDialog();
                            LemonBubble.showError(getContext(), "操作失败", 1000);
                        }
                    });
                    cancelTimer();
                }
            }
        }
    }

    @Override
    public void onStart()
    {
        super.onStart();
        BrocastReceiverUtil.registerReceiver(getContext(), receiver);
    }

    @Override
    public void onStop()
    {
        super.onStop();
        BrocastReceiverUtil.unRegisterReceiver(receiver);
    }
}
