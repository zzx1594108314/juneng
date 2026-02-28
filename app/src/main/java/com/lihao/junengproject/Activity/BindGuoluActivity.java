package com.lihao.junengproject.Activity;

import android.content.Intent;
import android.location.Location;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lihao.junengproject.Bean.Boilers;
import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.GPSUtils;
import com.lihao.junengproject.dialog.AlertDialog;
import com.wby.utility.ToastUtil;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BindGuoluActivity extends BaseActivity
{
    private String TAG = "BindGuoluActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    private ImageView mBack;
    private TextView txtmsg;
    private TextView txtsid;

    private TextView valueTv1;

    private TextView valueTv2;

    private TextView valueTv3;

    private TextView valueTv4;

    private TextView valueTv5;

    private TextView valueTv6;

    private TextView valueTv7;

    private RelativeLayout bindLayout;

    private LinearLayout infoLayout;

    Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    String[] msg1 = (String[]) msg.obj;
                    txtsid.setText("锅炉：" + msg1[0]);
                    txtmsg.setText(msg1[1]);
                    break;
            }
            super.handleMessage(msg);
        }
    };

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_bind;
    }

    @Override
    public void initView()
    {
        mBack = (ImageView) findViewById(R.id.img_back);
        txtmsg = (TextView) findViewById(R.id.txtmsg);
        txtsid = (TextView) findViewById(R.id.txt_sid);
        valueTv1 = findViewById(R.id.state1);
        valueTv2 = findViewById(R.id.state2);
        valueTv3 = findViewById(R.id.state3);
        valueTv4 = findViewById(R.id.state4);
        valueTv5 = findViewById(R.id.state5);
        valueTv6 = findViewById(R.id.state6);
        valueTv7 = findViewById(R.id.state7);
        bindLayout = findViewById(R.id.bind_layout);
        infoLayout = findViewById(R.id.info_layout);

    }

    @Override
    public void initData()
    {
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);

        Intent intent = getIntent();

        final String result = intent.getStringExtra("result");
        final String[] info = result.split("\\s+");

//        final String wifiname = info[1];
        String[] infos = new String[2];
        infos[0] = info[0];

        new AlertDialog(BindGuoluActivity.this).builder().setTitle("提示").setImagetitle(R.mipmap.alarm).setMsg("请选择操作控制器" + info[0]).setPositiveButton("绑定", new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                bindLayout.setVisibility(View.VISIBLE);
                infoLayout.setVisibility(View.GONE);
                try {
                    Map<String, String> ps = new HashMap<>();
                    ps.put("screatname", "1");
                    ps.put("screatword", "2");
                    ps.put("sign", "3");
                    ps.put("account", MyApplication.sp.GetMobile());
                    ps.put("companyname", MyApplication.sp.GetCompanyname());
                    ps.put("serialnumber", info[0]);
                    ps.put("wifiname", "1111");
                    Log.i("ps", ps.toString());
                    showLoadingDialog();
                    httpExecutor.postFormAsync(Api.BindBoiler, null, ps, new HttpExecutor.HttpCallback()
                    {
                        @Override
                        public void onSuccess(String response)
                        {
                            hideLoadingDialog();
                            try
                            {
                                JSONObject object = new JSONObject(response);
                                if (object.getString("resultcode").equals("0")) {
                                    // ToastUtil.showToast(BindGuoluActivity.this, "绑定锅炉成功");
                                    getLocation(info[0]);
                                    JSONObject ob = object.getJSONObject("data");
                                    List<Boilers> list = new ArrayList<Boilers>();
                                    Boilers boilers = new Boilers();
                                    boilers.setSerialnumber(ob.getString("serialnumber"));
                                    boilers.setModel(ob.getString("model"));
                                    boilers.setWorkstate(ob.getString("workstate"));
                                    boilers.setConnstate(ob.getString("connstate"));
                                    boilers.setImage(ob.getString("image"));
                                    Message msg = new Message();
                                    infos[1] = "绑定锅炉成功";
                                    msg.obj = infos;//message的内容
                                    msg.what = 1;//指定message
                                    handler.sendMessage(msg);//handler发送message
                                    list.add(boilers);

                                } else {
                                    Message msg = new Message();
                                    infos[1] = object.getString("message");
                                    msg.obj = infos;//message的内容
                                    msg.what = 1;//指定message
                                    handler.sendMessage(msg);//handler发送message
                                }

                            } catch (JSONException e)
                            {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onFailure(int errorCode, String errorMessage)
                        {
                            hideLoadingDialog();
                            ToastUtil.showToast(BindGuoluActivity.this, "当前没有网络！");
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
        }).setNegativeButton("取消", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                bindLayout.setVisibility(View.GONE);
//                infoLayout.setVisibility(View.VISIBLE);
//                getBoilerInfo(info[0]);

            }
        }).show();
    }

    private void getBoilerInfo(String serialnumber)
    {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("serialnumber", serialnumber);
            httpExecutor.postFormAsync(Api.GETBOILERINFO, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            JSONObject json = new JSONObject(object.getString("data"));
                            String serialnumber = json.getString("serialnumber");
                            String model = json.getString("model");
                            String userdData = json.getString("usedData");
                            String activetime = json.getString("activetime");
                            String endtime = json.getString("endtime");
                            String status = json.getString("status");
                            String connstate = json.getString("connstate");
                            valueTv1.setText(serialnumber);
                            valueTv2.setText(model);
                            if (!TextUtils.isEmpty(userdData))
                            {
                                valueTv3.setText(userdData + "MB");
                            }
                            valueTv4.setText(activetime);
                            valueTv5.setText(endtime);
                            valueTv6.setText(status);
                            valueTv7.setText(connstate);
                        }

                    } catch (JSONException e)
                    {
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

    private void getLocation(String serialnumber)
    {
        GPSUtils.getInstance(this).getLngAndLat(new GPSUtils.OnLocationResultListener()
        {
            @Override
            public void onLocationResult(Location location)
            {
                //纬度
                double latitude = location.getLatitude();
                //经度
                double longitude = location.getLongitude();
                sendPosition(latitude, longitude, serialnumber);
            }

            @Override
            public void OnLocationChange(Location location)
            {
                //纬度
                double latitude = location.getLatitude();
                //经度
                double longitude = location.getLongitude();
                sendPosition(latitude, longitude, serialnumber);
                GPSUtils.getInstance(getApplicationContext()).removeListener();
            }
        });
    }

    private void sendPosition(double latitude, double longitude, String serialnumber)
    {
        try
        {
            Map<String, String> ps = new HashMap<>();
            ps.put("screatname", "1");
            ps.put("screatword", "2");
            ps.put("sign", "3");
            ps.put("EW", String.valueOf(longitude));
            ps.put("NS", String.valueOf(latitude));
            ps.put("serialnumber", serialnumber);
            httpExecutor.postFormAsync(Api.SENDPOSITION, null, ps, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {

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
    public void initListener()
    {
        mBack.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });
    }
}
