package com.lihao.junengproject.Activity;

import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;


import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.ToastUtils;
import com.wby.utility.ToastUtil;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AlertteltphonenumTwoActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "AlertteltphonenumTwoActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    EditText mYzm, mTelephone;
    TextView mGetyzm;
    TextView mConfim;
    ImageView mBack;
    private CountDownTimer time;

    @Override
    public int getLayoutId()
    {
        return R.layout.altertelephonenumber2;
    }

    @Override
    public void initView()
    {
        mYzm = findViewById(R.id.edt_yzm);
        mGetyzm = findViewById(R.id.btn_yzm);
        mConfim = findViewById(R.id.btn_confirm);
        mBack = findViewById(R.id.img_back);
        mTelephone = findViewById(R.id.edt_telephone);
        time = new TimeCount(60000, 1000);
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
                getYzmNew();
                break;
            case R.id.btn_confirm:
                confirmNew();
                break;

        }

    }

    private void confirmNew()
    {
        if (TextUtils.isEmpty(mYzm.getText()))
        {
            ToastUtils.s(AlertteltphonenumTwoActivity.this, "您还未输入验证码！");
            return;
        }
        showLoadingDialog();
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("newMobile", mTelephone.getText().toString());
            params.put("id", MyApplication.sp.GetId());
            params.put("code", mYzm.getText().toString());
            httpExecutor.postFormAsync(Api.ChangeAccount_NewVerifyCode, null, params, new HttpExecutor.HttpCallback()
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
                            ToastUtils.s(AlertteltphonenumTwoActivity.this, "验证成功");
                            finish();

                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtils.s(AlertteltphonenumTwoActivity.this, "验证码失效");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtils.s(AlertteltphonenumTwoActivity.this, "验证码错误");
                        } else if (object.getString("resultcode").equals("3"))
                        {
                            ToastUtils.s(AlertteltphonenumTwoActivity.this, "设置失败");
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
            params.put("id", MyApplication.sp.GetId());
            params.put("sign", "3");
            params.put("newMobile", mTelephone.getText().toString());
            httpExecutor.postFormAsync(Api.ChangeAccount_NewSendCode, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            ToastUtil.showToast(AlertteltphonenumTwoActivity.this, "发送成功");

                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtil.showToast(AlertteltphonenumTwoActivity.this, "发送失败");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtil.showToast(AlertteltphonenumTwoActivity.this, "手机号已被绑定");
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
