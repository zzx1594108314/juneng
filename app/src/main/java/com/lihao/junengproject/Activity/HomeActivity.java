package com.lihao.junengproject.Activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.lihao.junengproject.Bean.Boilers;
import com.lihao.junengproject.Custom.PullToRefreshView;
import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.Intents;
import com.lihao.junengproject.Util.ToastUtils;
import com.lihao.junengproject.adapter.GuoluAdapter;
import com.lihao.junengproject.dialog.CustomDialog;
import com.lihao.junengproject.dialog.Popwindow;
import com.wby.utility.ToastUtil;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeActivity extends BaseActivity implements PullToRefreshView.OnHeaderRefreshListener, PullToRefreshView.OnFooterRefreshListener
{
    private String TAG = "HomeActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    private final static int SCANNIN_GREQUEST_CODE = 2;
    private final static int SCAN_OPEN_GPS = 3;
    public static int REFRESH = 1;

    ListView mListView;
    GuoluAdapter mAdapter;
    ImageView mAdd;
    private ImageView moreIv;

    PullToRefreshView main_pull_refresh_view;
    int currentModel = REFRESH;
    private long touchTime = 0;
    private List<Boilers> list;
    private Popwindow pop = null;
    private PopupWindow pop3;
    private TextView emptyTv;


    /**
     * 4000锁机标志位
     */
    private String flag = "255";


    @Override
    public int getLayoutId()
    {
        return R.layout.activity_home;
    }

    @Override
    public void initView()
    {
        main_pull_refresh_view = findViewById(R.id.system_main_pull_refresh_view);
        mListView = findViewById(R.id.lv_guolu);
        mAdd = findViewById(R.id.img_add);
        moreIv = findViewById(R.id.img_person);
        emptyTv = findViewById(R.id.tv_nonews);
        setupTransparentNavigation();
    }

    @Override
    public void initData()
    {
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);

        list = new ArrayList<Boilers>();
        mAdapter = new GuoluAdapter(HomeActivity.this, list);
        mListView.setAdapter(mAdapter);
//        getDate();
//        getDataNew();
    }

    @Override
    public void initListener()
    {
        main_pull_refresh_view.setOnHeaderRefreshListener(this);
        main_pull_refresh_view.setOnFooterRefreshListener(this);
        moreIv.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(HomeActivity.this, MyActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });

        mAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (requestLocation())
                {
                    //需要定位权限,没有获取权限
                    ActivityCompat.requestPermissions(HomeActivity.this, new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                    }, 100);
                    ToastUtils.s(HomeActivity.this, "没有获取定位权限");
                }
                else if (openGPS())
                {
                    Intent i = new Intent();
                    i.setAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(i, SCAN_OPEN_GPS);
                }
                else
                {
                    Intent intent = new Intent();
                    intent.setClass(HomeActivity.this, MipcaCaptureActivity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivityForResult(intent, SCANNIN_GREQUEST_CODE);
                }
            }
        });
        mListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, final int i, long l) {
                final TextView sonview = view.findViewById(R.id.txt_serialnumber);
                TextView txt_workstate = view.findViewById(R.id.txt_workstate);
                //  CRC IBM校验唯一ID号,判断成功之后才允许进入
                //Log.i("点击的锅炉", sonview.getText().toString() + "\\" + list.get(i).getShowenable());
                if (txt_workstate.getText().equals("不在线"))
                {
                    ToastUtils.s(HomeActivity.this,"设备不在线，请确认设备在线再操作!");
                }
                else
                {
                    checkLock(list.get(i).getApikey(), list.get(i).getOid(), i, list.get(i).getIsmqtt());
                }
            }
        });
        mListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, final int i, long l) {
                //final TextView sonview = (TextView) view.findViewById(R.id.txt_serialnumber);
                LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                final View popupWindowView = inflater.inflate(R.layout.guolu_long_click, null);

                pop3 = new PopupWindow(popupWindowView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, true);
                pop3.setBackgroundDrawable(new ColorDrawable());
                pop3.setOutsideTouchable(true);
                pop3.setAnimationStyle(R.style.mypopwindow_anim_style);
                pop3.setOnDismissListener(new PopupWindow.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        pop3 = null;
                    }
                });
                final TextView detail = popupWindowView.findViewById(R.id.detail);
                final TextView unbind = popupWindowView.findViewById(R.id.unbind);
                final TextView cancel = popupWindowView.findViewById(R.id.cancel);
                final TextView forhelp = popupWindowView.findViewById(R.id.forhelp);
                final TextView rename = popupWindowView.findViewById(R.id.rename);
                final TextView warnInfo = popupWindowView.findViewById(R.id.warn_data);
//                final TextView runData = popupWindowView.findViewById(R.id.run_data);
//                detail.setOnClickListener(new View.OnClickListener()
//                {
//                    @Override
//                    public void onClick(View v)
//                    {
//                        pop3.dismiss();
//                        Intent detail = new Intent(HomeActivity.this, BoilerInfoActivity.class);
//                        detail.putExtra("serialnumber", list.get(i).getSerialnumber());
//                        startActivity(detail);
//                    }
//                });
//
//                runData.setOnClickListener(new View.OnClickListener()
//                {
//                    @Override
//                    public void onClick(View v)
//                    {
//                        pop3.dismiss();
//                        Intent run = new Intent(HomeActivity.this, TabWidgetActivity.class);
//                        run.putExtra("serialnumber", list.get(i).getSerialnumber());
//                        startActivity(run);
//                    }
//                });

                unbind.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        new AlertDialog.Builder(HomeActivity.this).setTitle("温馨提示").setMessage("确定解除绑定？")
                                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        unBind(i);
                                        pop3.dismiss();
                                    }
                                }).setNegativeButton("取消", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                            }
                        }).show();

                    }
                });
                rename.setOnClickListener(new View.OnClickListener()
                {
                    @Override
                    public void onClick(View view)
                    {
                        pop3.dismiss();
                        CustomDialog dialog = new CustomDialog(HomeActivity.this);
                        final EditText editText = (EditText) dialog.getEditText();
                        dialog.setTitle("重命名");
                        dialog.setOnPositiveListener(new View.OnClickListener()
                        {
                            @Override
                            public void onClick(View view)
                            {
                                String name = editText.getText().toString();
                                if (TextUtils.isEmpty(name) || name.trim().length() == 0)
                                {
                                    name = "";
                                }
                                reName(list.get(i).getSerialnumber(), name.trim(), i);
                                dialog.dismiss();
                            }
                        });
                        dialog.setOnNegativeListener(new View.OnClickListener()
                        {
                            @Override
                            public void onClick(View view)
                            {
                                dialog.dismiss();
                            }
                        });
                        dialog.show();
                    }
                });

//                warnInfo.setOnClickListener(new View.OnClickListener()
//                {
//                    @Override
//                    public void onClick(View v)
//                    {
//                        pop3.dismiss();
//                        Intent warn = new Intent(HomeActivity.this, WarnHistoryActivity.class);
//                        warn.putExtra("serialnumber", list.get(i).getSerialnumber());
//                        startActivity(warn);
//                    }
//                });

                cancel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        pop3.dismiss();
                    }
                });
                pop3.showAsDropDown(view);

                return true;
            }
        });
    }

    @Override
    public void onHeaderRefresh(PullToRefreshView view)
    {
//        getDate();
        getDataNew();
    }

    @Override
    public void onFooterRefresh(PullToRefreshView view)
    {
        main_pull_refresh_view.onFooterRefreshComplete();
//        getDate();
        getDataNew();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event)
    {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (System.currentTimeMillis() - touchTime > 1500) {
                showStringToastMsg("再按一次退出应用");
                touchTime = System.currentTimeMillis();
            } else {
                finish();
            }
            return true;
        } else {
            return super.onKeyDown(keyCode, event);
        }
    }

    private void reName(String sid, String name, int i)
    {
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("account", MyApplication.sp.GetMobile());
            params.put("sid", sid);
            params.put("name", name);
            httpExecutor.postFormAsync(Api.BOILERRENAME, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    hideLoadingDialog();
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            list.get(i).setName(name);
                            mAdapter.updateView(HomeActivity.this, list);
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
        }catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /**
     * 检查是否锁机
     * @param apiKey apiKey
     * @param oid oid
     * @param i i
     */
    private void checkLock(String apiKey, String oid, int i, String ismqtt)
    {
        if (!"0".equals(ismqtt))
        {
            if (flag.equals(list.get(i).getLockState()))
            {
                ToastUtils.s(HomeActivity.this,"设备已锁机，请解锁后再操作!");
            }
            else
            {
                Intent intent = new Intent(HomeActivity.this, BoilerNewDetailActivity.class);
                intent.putExtra("id", "3");
                intent.putExtra("serialnumber", list.get(i).getSerialnumber());
                intent.putExtra("oid", list.get(i).getProductId());
                intent.putExtra("apikey", list.get(i).getApikey());
                intent.putExtra("connstate", list.get(i).getConnstate());
                intent.putExtra("model", list.get(i).getModel());
                intent.putExtra("Qtwo", list.get(i).getQtwo());
                intent.putExtra("Qthree", list.get(i).getQthree());
                intent.putExtra("ismqtt", ismqtt);
                startActivity(intent);
            }

        }
    }

    private boolean requestLocation()
    {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            return true;
        }
        return false;
    }

    private boolean openGPS()
    {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        //获取所有可用的位置提供器
        List<String> providers = locationManager.getProviders(true);

        if (!providers.contains(LocationManager.GPS_PROVIDER) && !providers.contains(LocationManager.NETWORK_PROVIDER))
        {
            return true;
        }
        return false;
    }

    //后台获取锅炉列表
    private void getDataNew()
    {
        showLoadingDialog();
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "");
            params.put("screatword", "");
            params.put("sign", "3");
            params.put("account", MyApplication.sp.GetMobile());
            httpExecutor.postFormAsync(Api.GetBoilersList, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    hideLoadingDialog();
                    try {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0")) {
                            list.clear();
                            //bpara.clearboiler();
                            JSONArray oba = object.getJSONArray("data");
                            for (int i = 0; i < oba.length(); i++) {
                                JSONObject ob = oba.getJSONObject(i);
                                Boilers boilers = new Boilers();
                                boilers.setSerialnumber(ob.getString("deviceName"));
                                boilers.setModel(ob.getString("model"));
                                boilers.setOid(ob.getString("productId"));
                                boilers.setConnstate(ob.getString("connstate"));
                                boilers.setApikey(ob.getString("apikey"));
                                boilers.setName(ob.getString("name"));
                                boilers.setImage(ob.getString("image"));
                                boilers.setLockState(ob.getString("lockstate"));
                                boilers.setIsmqtt(ob.getString("ismqtt"));
                                boilers.setQtwo(ob.getString("Q2"));
                                boilers.setQthree(ob.getString("Q3"));
                                boilers.setProductId(ob.getString("productId"));
                                list.add(boilers);
                            }
                            if (list.size() == 0)
                            {
                                emptyTv.setVisibility(View.VISIBLE);
                                main_pull_refresh_view.setVisibility(View.GONE);
                            }
                            else
                            {
                                emptyTv.setVisibility(View.GONE);
                                main_pull_refresh_view.setVisibility(View.VISIBLE);
                                mAdapter.updateView(HomeActivity.this, list);
                                main_pull_refresh_view.onHeaderRefreshComplete();
                            }
                        }
                        hideLoadingDialog();
                        // getDeviceItems();
                    } catch (JSONException e) {
                        e.printStackTrace();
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

        }catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private void unBind(final int i) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("account", MyApplication.sp.GetMobile());
            params.put("serialnumber", list.get(i).getSerialnumber());
            httpExecutor.postFormAsync(Api.RelieveBindBoiler, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    Log.i("解绑", response);
                    JSONObject object = null;
                    try {
                        object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0")) {
                            ToastUtils.s(HomeActivity.this, "解绑成功");
                            deletePosition(list.get(i).getSerialnumber());
                            list.remove(i);
                            mAdapter.updateView(HomeActivity.this, list);
                        } else {
                            ToastUtils.s(HomeActivity.this, "解绑失败");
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

    private void deletePosition(String number)
    {
        try
        {
            Map<String, String> ps = new HashMap<>();
            ps.put("screatname", "1");
            ps.put("screatword", "2");
            ps.put("sign", "3");
            ps.put("serialnumber", number);
            httpExecutor.postFormAsync(Api.DELETEPOSITION, null, ps, new HttpExecutor.HttpCallback()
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
    protected void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode)
        {
            case 0:
                Log.i("default", "wqwqw");
                break;
            case SCANNIN_GREQUEST_CODE:
                if (resultCode == RESULT_OK)
                {
                    Bundle bundle = data.getExtras();
                    //显示扫描到的内容
                    Log.i("扫描", bundle.getString("result"));
                    Log.i("扫描", MyApplication.sp.GetIdentity());
                    bundle.putString("result", bundle.getString("result"));
                    String[] info = bundle.getString("result").split("\\s+");
                    if (MyApplication.sp.GetIdentity().equals("seller"))
                    {
//                        String[] info = bundle.getString("result").split("\\s+");
//                        bundle.putString("serialnumber", info[0].toString());
//                        bundle.putString("name", info[1].substring(1, info[1].length() - 1));
//                        Intents.getIntents().Intent(GuolulistActivity.this, GuolulinkActivity.class, bundle);
                    } else if (MyApplication.sp.GetIdentity().equals("user"))
                    {
                        if (info.length != 1)
                        {
                            Intents.getIntents().Intent(HomeActivity.this, BindGuoluActivity.class, bundle);
                        }

                    }
                }
                break;
            case SCAN_OPEN_GPS:
                if (openGPS())
                {
                    ToastUtil.showToast(HomeActivity.this, "没有开启定位服务");
                }
                break;
        }
    }

    private void setupTransparentNavigation() {
        Window window = getWindow();

        // 透明导航栏
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        }

        // 设置导航栏颜色为透明
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setNavigationBarColor(Color.TRANSPARENT);

            // 让内容延伸到导航栏区域
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        getDataNew();
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        if (pop3 != null && pop3.isShowing()) {
            pop3.dismiss();
        }
    }
}
