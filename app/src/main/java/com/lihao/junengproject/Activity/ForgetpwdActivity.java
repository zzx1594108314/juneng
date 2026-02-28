package com.lihao.junengproject.Activity;

import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.UserHelp;
import com.wby.utility.ToastUtil;

import net.tsz.afinal.http.AjaxCallBack;
import net.tsz.afinal.http.AjaxParams;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

public class ForgetpwdActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "AlertteltphonenumTwoActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;
    // 默认使用中国区号
    private static final String DEFAULT_COUNTRY_ID = "42";
    EditText mTelephone, mYzm, mNewPwd, mConfirmPwd;
    Button mForgotpwd;
    ImageView mBack;
    TextView mGetyzm;
    private CountDownTimer time;

    @Override
    public void onClick(View v)
    {
        switch (v.getId())
        {
            case R.id.btn_yzm:
                getYzmNew();
                break;
            case R.id.btn_forgotpwd:
                RegisterNew();
                break;
            case R.id.img_back:
                finish();
                break;
        }
    }

    @Override
    public int getLayoutId()
    {
        return R.layout.forgetpwd;
    }

    @Override
    public void initView()
    {
        mTelephone = (EditText) findViewById(R.id.edt_telephonenum);
        mYzm = (EditText) findViewById(R.id.edt_yzm);
        mNewPwd = (EditText) findViewById(R.id.edt_newpwd);
        mConfirmPwd = (EditText) findViewById(R.id.edt_confirmpwd);
        mGetyzm = findViewById(R.id.btn_yzm);
        mForgotpwd = (Button) findViewById(R.id.btn_forgotpwd);
        mBack = (ImageView) findViewById(R.id.img_back);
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
        mGetyzm.setOnClickListener(this);
        mForgotpwd.setOnClickListener(this);
        mBack.setOnClickListener(this);
    }


    private void getYzmNew()
    {
        if (TextUtils.isEmpty(mTelephone.getText()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "手机号不能为空");
            return;
        }
        if (UserHelp.checkzhengze(mTelephone, "^1\\d{10}$"))
        {
            try
            {
                Map<String, String> ps = new HashMap<>();
                ps.put("screatname", "1");
                ps.put("screatword", "2");
                ps.put("sign", "3");
                ps.put("mobile", mTelephone.getText().toString());
                httpExecutor.postFormAsync(Api.Recover_Mobile, null, ps, new HttpExecutor.HttpCallback()
                {
                    @Override
                    public void onSuccess(String response)
                    {
                        try
                        {
                            JSONObject object = new JSONObject(response);
                            if (object.getString("resultcode").equals("0"))
                            {
                                Log.i("验证码", "发送成功");
                                time.start();
                            } else if (object.getString("resultcode").equals("1"))
                            {
                                ToastUtil.showToast(ForgetpwdActivity.this, "无此用户!");
                            } else if (object.getString("resultcode").equals("2"))
                            {
                                ToastUtil.showToast(ForgetpwdActivity.this, "保存失败!");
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
        } else
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "请输入正确的手机号码!");
        }
    }


    private void RegisterNew()
    {
        if (TextUtils.isEmpty(mTelephone.getText().toString()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "请输入手机号");
            return;
        }
        if (TextUtils.isEmpty(mYzm.getText().toString()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "请输入验证码");
            return;
        }
        if (TextUtils.isEmpty(mNewPwd.getText().toString()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "请输入新密码");
            return;
        }
        if (TextUtils.isEmpty(mConfirmPwd.getText().toString()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "请输入确认密码");
            return;
        }
        if (!mNewPwd.getText().toString().equals(mConfirmPwd.getText().toString()))
        {
            ToastUtil.showToast(ForgetpwdActivity.this, "两次新密码不一致!");
            return;
        }
        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("mobile", mTelephone.getText().toString());
            params.put("code", mYzm.getText().toString());
            params.put("password", mConfirmPwd.getText().toString());
            httpExecutor.postFormAsync(Api.Recover_Password, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    hideLoadingDialog();
                    Log.i("找回密码", response);
                    try
                    {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            ToastUtil.showToast(ForgetpwdActivity.this, "修改成功");
                            finish();
                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtil.showToast(ForgetpwdActivity.this, "验证码失效");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtil.showToast(ForgetpwdActivity.this, "验证码错误");
                        } else if (object.getString("resultcode").equals("3"))
                        {
                            ToastUtil.showToast(ForgetpwdActivity.this, "设置失败");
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
