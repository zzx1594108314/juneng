package com.lihao.junengproject.Activity;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import com.lihao.junengproject.MyApplication;
import com.lihao.junengproject.Okhttp.Api;
import com.lihao.junengproject.Okhttp.HttpExecutor;
import com.lihao.junengproject.Okhttp.OkHttpManager;
import com.lihao.junengproject.R;
import com.lihao.junengproject.Util.Intents;
import com.lihao.junengproject.Util.ToastUtils;

import net.tsz.afinal.http.AjaxCallBack;
import net.tsz.afinal.http.AjaxParams;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "LoginActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    private EditText mTelephone, mPwd;
    private CheckBox mBox;
    private Button btn;
    private TextView register, forgetpwd;

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_login;
    }

    @Override
    public void initView()
    {
        btn = (Button) findViewById(R.id.btn_login);
        register = (TextView) findViewById(R.id.txt_register);
        forgetpwd = (TextView) findViewById(R.id.txt_forgetpwd);
        mTelephone = (EditText) findViewById(R.id.edt_telephonenum);
        mPwd = (EditText) findViewById(R.id.edt_pwd);
        mBox = (CheckBox) findViewById(R.id.cb);
    }

    @Override
    public void initData()
    {
        // 初始化
        okHttpManager = OkHttpManager.getInstance(this);
        httpExecutor = HttpExecutor.getInstance(okHttpManager);
    }

    @Override
    public void initListener()
    {
        btn.setOnClickListener(this);
        register.setOnClickListener(this);
        forgetpwd.setOnClickListener(this);
    }


    @Override
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.btn_login:
                login();

                break;
            case R.id.txt_register:
                Intents.getIntents().Intent(this, RegisterActivity.class);
                break;
            case R.id.txt_forgetpwd:
                Intents.getIntents().Intent(this, ForgetpwdActivity.class);
                break;

        }
    }

    private void login()
    {
        if (TextUtils.isEmpty(mTelephone.getText()))
        {
            ToastUtils.s(LoginActivity.this, "请输入手机号");
            return;
        }
        if (TextUtils.isEmpty(mPwd.getText()))
        {
            ToastUtils.s(LoginActivity.this, "请输入密码");
            return;
        }
//        Login();
        LoginNEW();
    }

    private void LoginNEW()
    {
        showLoadingDialog();
        Map<String, String> params = new HashMap<>();
        params.put("screatname", "1");
        params.put("screatword", "2");
        params.put("sign", "3");
        params.put("username", mTelephone.getText().toString());
        params.put("password", mPwd.getText().toString());

        httpExecutor.postFormAsync(Api.Login, null, params, new HttpExecutor.HttpCallback()
        {
            @Override
            public void onSuccess(String response)
            {
                hideLoadingDialog();
                Log.i("登录", response);
                try
                {
                    JSONObject object = new JSONObject(response);
                    if (object.getString("resultcode").equals("0"))
                    {
                        JSONObject ob = object.getJSONObject("data");
                        MyApplication.sp.setIdentity(ob.getString("identity"));
                        MyApplication.sp.setId(ob.getString("id"));
                        MyApplication.sp.setMobile(mTelephone.getText().toString());
                        MyApplication.sp.setPwd(mPwd.getText().toString());


                        MyApplication.sp.setAccountName(mTelephone.getText().toString());
                        Intents.getIntents().Intent(LoginActivity.this, HomeActivity.class);
                        finish();
                    } else if (object.getString("resultcode").equals("1"))
                    {
                        ToastUtils.s(LoginActivity.this, "用户名错误");
                    } else if (object.getString("resultcode").equals("2"))
                    {
                        ToastUtils.s(LoginActivity.this, "密码错误");
                    } else if (object.getString("resultcode").equals("3"))
                    {
                        ToastUtils.s(LoginActivity.this, "账户已被冻结");
                    }

                } catch (JSONException e)
                {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int errorCode, String errorMessage)
            {
                ToastUtils.s(LoginActivity.this, "登录失败，请检查网络！");
                hideLoadingDialog();
            }

            @Override
            public void onProgress(long bytesWritten, long totalBytes)
            {

            }
        }, TAG);
    }
}
