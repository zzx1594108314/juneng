package com.lihao.junengproject.Activity;

import android.content.Intent;
import android.net.Uri;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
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


import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

public class RegisterActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "RegisterActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    // 默认使用中国区号
    private static final String DEFAULT_COUNTRY_ID = "42";
    Button mReg;
    TextView mGetyzm;
    ImageView mBack;
    EditText mCompanyname, mUsername, mAdress, mTelephoneNum, mYzm, mPwd;
    private TimeCount time;
    private TextView service;
    private CheckBox agree;

    @Override
    public void onClick(View v)
    {
        switch (v.getId()) {
            case R.id.btn_yzm:
                //获取验证码
                getYzm();
                break;
            case R.id.btn_reg:
                //注册
                if (TextUtils.isEmpty(mCompanyname.getText())) {
                    ToastUtil.showToast(this, "请输入公司名称");
                    return;
                }
                if (TextUtils.isEmpty(mUsername.getText())) {
                    ToastUtil.showToast(this, "请输入用户名");
                    return;
                }
                if (TextUtils.isEmpty(mAdress.getText())) {
                    ToastUtil.showToast(this, "请输入联系地址");
                    return;
                }
                if (TextUtils.isEmpty(mTelephoneNum.getText())) {
                    ToastUtil.showToast(this, "请输入手机号码");
                    return;
                }
                if (TextUtils.isEmpty(mYzm.getText())) {
                    ToastUtil.showToast(this, "请输入验证码");
                    return;
                }
                if (TextUtils.isEmpty(mPwd.getText())) {
                    ToastUtil.showToast(this, "请输入密码");
                    return;
                }
                if (!agree.isChecked())
                {
                    ToastUtil.showToast(this, "请勾选协议框");
                    return;
                }

                if (UserHelp.isNetworkConnected(RegisterActivity.this)) {
                    Register();
                } else {
                    ToastUtil.showToast(RegisterActivity.this, "当前网络不可用!");
                }

                break;
            case R.id.img_back:
                finish();
                break;
            case R.id.service:
                Intent intent = new Intent();
                intent.setAction("android.intent.action.VIEW");
                Uri content_url = Uri.parse("http://118.178.59.142:2222/PPUA.html");//此处填链接
                intent.setData(content_url);
                startActivity(intent);
                break;


        }
    }

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_register;
    }

    @Override
    public void initView()
    {
        mGetyzm = findViewById(R.id.btn_yzm);
        mReg = (Button) findViewById(R.id.btn_reg);
        mBack = (ImageView) findViewById(R.id.img_back);
        mCompanyname = (EditText) findViewById(R.id.edt_companyname);
        mUsername = (EditText) findViewById(R.id.edt_username);
        mAdress = (EditText) findViewById(R.id.edt_adress);
        mTelephoneNum = (EditText) findViewById(R.id.edt_telephonenum);
        mYzm = (EditText) findViewById(R.id.edt_yzm);
        mPwd = (EditText) findViewById(R.id.edt_newpwd);
        service = findViewById(R.id.service);
        agree = findViewById(R.id.agree_button);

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
        mReg.setOnClickListener(this);
        mBack.setOnClickListener(this);
        service.setOnClickListener(this);
    }

    private void Register() {
        HashMap<String, String> params = new HashMap<>();
        params.put("screatname", "1");
        params.put("screatword", "2");
        try {
            params.put("sign", "3");
            params.put("mobile", mTelephoneNum.getText().toString());
            params.put("code", mYzm.getText().toString());
            params.put("password", mPwd.getText().toString());
            params.put("companyname", mCompanyname.getText().toString());
            params.put("contactname", mUsername.getText().toString());
            params.put("address", mAdress.getText().toString());
            httpExecutor.postFormAsync(Api.Register_Password, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    hideLoadingDialog();
                    Log.i("注册", response);
                    try {
                        JSONObject object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0")) {
                            ToastUtil.showToast(RegisterActivity.this, "注册成功");
                            MyApplication.sp.setCompanyname(mCompanyname.getText().toString());
                            MyApplication.sp.setContactname(mUsername.getText().toString());
                            MyApplication.sp.setAddress(mAdress.getText().toString());
                            MyApplication.sp.setMobile(mTelephoneNum.getText().toString());

                            finish();
                        } else if (object.getString("resultcode").equals("1")) {
                            ToastUtil.showToast(RegisterActivity.this, "验证码失效");
                        } else if (object.getString("resultcode").equals("2")) {
                            ToastUtil.showToast(RegisterActivity.this, "验证码错误");
                        } else if (object.getString("resultcode").equals("3")) {
                            ToastUtil.showToast(RegisterActivity.this, "注册失败");
                        }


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

        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    private void getYzm() {
        if (TextUtils.isEmpty(mTelephoneNum.getText())) {
            ToastUtil.showToast(RegisterActivity.this, "手机号不能为空");
            return;
        }

        if (UserHelp.isNetworkConnected(RegisterActivity.this)) {

            if (UserHelp.checkzhengze(mTelephoneNum, "^1\\d{10}$")) {
                HashMap<String, String> ps = new HashMap<>();
                try {
                    ps.put("screatname", "1");
                    ps.put("screatword", "2");
                    ps.put("sign", "3");
                    ps.put("mobile", mTelephoneNum.getText().toString());
                    httpExecutor.postFormAsync(Api.Register_Mobile, null, ps, new HttpExecutor.HttpCallback()
                    {
                        @Override
                        public void onSuccess(String response)
                        {
                            Log.i("验证码", response);
                            try {
                                JSONObject object = new JSONObject(response);
                                if (object.getString("resultcode").equals("0")) {
                                    Log.i("验证码", "发送成功");
                                    ToastUtil.showToast(RegisterActivity.this, "发送成功");
                                    time.start();
                                } else if (object.getString("message") != null) {
                                    ToastUtil.showToast(RegisterActivity.this, object.getString("message"));
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                ToastUtil.showToast(RegisterActivity.this, e.toString());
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
                    ToastUtil.showToast(RegisterActivity.this, e.toString());
                }
            } else {
                ToastUtil.showToast(RegisterActivity.this, "请输入正确的手机号码!");
            }
        } else {
            ToastUtil.showToast(RegisterActivity.this, "当前网络不可用!");
        }

    }

    class TimeCount extends CountDownTimer
    {
        public TimeCount(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);// 参数依次为总时长,和计时的时间间隔
        }

        @Override
        public void onFinish() {// 计时完毕时触发
            mGetyzm.setText("重新获取");
            mGetyzm.setClickable(true);
            mGetyzm.setPressed(false);
        }

        @Override
        public void onTick(long millisUntilFinished) {// 计时过程显示
            mGetyzm.setClickable(false);
            mGetyzm.setPressed(true);
            mGetyzm.setText(millisUntilFinished / 1000 + "秒后重新获取");
        }
    }

}
