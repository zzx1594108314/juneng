package com.lihao.junengproject.Activity;

import android.content.Intent;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;


import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.Intents;
import com.lihao.junengproject.Util.ToastUtils;
import com.wby.utility.ToastUtil;

import net.tsz.afinal.http.AjaxCallBack;
import net.tsz.afinal.http.AjaxParams;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

public class AlertteltphonenumOneActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "AlertteltphonenumOneActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    TextView mCurrentTel;
    EditText mYzm;
    TextView mGetyzm;
    TextView mConfim;
    ImageView mBack;
    private CountDownTimer time;

    @Override
    public int getLayoutId()
    {
        return R.layout.altertelephonenumber;
    }

    @Override
    public void initView()
    {
        mCurrentTel = findViewById(R.id.txt_tel);
        mYzm = findViewById(R.id.edt_yzm);
        mGetyzm = findViewById(R.id.btn_yzm);
        mConfim = findViewById(R.id.btn_confirm);
        mBack = findViewById(R.id.img_back);
        time = new TimeCount(60000, 1000);

    }

    @Override
    public void initData()
    {

        mCurrentTel.setText(MyApplication.sp.GetMobile());
        // 初始化
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);
    }

    @Override
    public void initListener()
    {
        mBack.setOnClickListener(this);
        mGetyzm.setOnClickListener(this);
        mConfim.setOnClickListener(this);
    }

    @Override
    public void onClick(View view)
    {

        switch (view.getId())
        {
            case R.id.img_back:
                finish();
                break;
            case R.id.btn_yzm:
                //获取验证码
                time.start();
//                getYzm();
                getYzmNew();
                break;
            case R.id.btn_confirm:
//                confirm();
                confirmNew();
                break;


        }


    }


    private void confirmNew()
    {
        if (TextUtils.isEmpty(mYzm.getText()))
        {
            ToastUtils.s(AlertteltphonenumOneActivity.this, "您还未输入验证码！");
            return;
        }
        showLoadingDialog();
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("mobile", mCurrentTel.getText().toString());
            params.put("code", mYzm.getText().toString());
            httpExecutor.postFormAsync(Api.ChangeAccount_OldVerifyCode, null, params, new HttpExecutor.HttpCallback()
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
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "验证成功");

                            Intent intent = new Intent(AlertteltphonenumOneActivity.this,
                                    AlertteltphonenumTwoActivity.class);
                            startActivity(intent);
                            finish();

                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "验证码失效");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "验证码错误");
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
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }


    private void getYzmNew()
    {
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("mobile", mCurrentTel.getText().toString());
            httpExecutor.postFormAsync(Api.ChangeAccount_OldSendCode, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "发送成功");

                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "发送失败");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtil.showToast(AlertteltphonenumOneActivity.this, "手机号已被绑定");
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
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }


    class TimeCount extends CountDownTimer
    {
        public TimeCount(long millisInFuture, long countDownInterval)
        {
            super(millisInFuture, countDownInterval);// 参数依次为总时长,和计时的时间间隔
        }

        @Override
        public void onFinish()
        {// 计时完毕时触发
            mGetyzm.setText("重新获取");
            mGetyzm.setClickable(true);
            mGetyzm.setPressed(false);
        }

        @Override
        public void onTick(long millisUntilFinished)
        {// 计时过程显示
            mGetyzm.setClickable(false);
            mGetyzm.setPressed(true);
            mGetyzm.setText(millisUntilFinished / 1000 + "秒后重新获取");
        }
    }
}
