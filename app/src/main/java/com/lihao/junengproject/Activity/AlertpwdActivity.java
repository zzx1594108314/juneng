package com.lihao.junengproject.Activity;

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

import net.tsz.afinal.http.AjaxCallBack;
import net.tsz.afinal.http.AjaxParams;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

public class AlertpwdActivity extends BaseActivity implements View.OnClickListener
{
    private String TAG = "AlertpwdActivity";
    private OkHttpManager okHttpManager;
    private HttpExecutor httpExecutor;

    EditText mNewpwd, mOldpwd, mConfirmpwd;
    TextView mConfim;
    ImageView mBack;

    @Override
    public int getLayoutId()
    {
        return R.layout.activity_alertpw;
    }

    @Override
    public void initView()
    {
        mBack = findViewById(R.id.img_back);
        mConfim = findViewById(R.id.btn_confirm);
        mNewpwd = findViewById(R.id.edt_newpwd);
        mOldpwd = findViewById(R.id.edt_oldpwd);
        mConfirmpwd = findViewById(R.id.edt_confirmpwd);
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
        mBack.setOnClickListener(this);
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
            case R.id.btn_confirm:
//                changePwd();
                changePwdNew();
                break;
        }
    }


    private void changePwdNew()
    {
        if (TextUtils.isEmpty(mOldpwd.getText()))
        {
            ToastUtils.s(this, "您还未输入旧密码");
            return;
        }
        if (TextUtils.isEmpty(mNewpwd.getText()))
        {
            ToastUtils.s(this, "您还未输入新密码！");
            return;
        }
        if (TextUtils.isEmpty(mConfirmpwd.getText()))
        {
            ToastUtils.s(this, "您还未输入确认密码！");
            return;
        }
        if (!TextUtils.equals(mNewpwd.getText(), mConfirmpwd.getText()))
        {
            ToastUtils.s(this, "您两次输入的密码不一致！");
            return;
        }

        try
        {
            Map<String, String> params = new HashMap<>();
            params.put("screatname", "1");
            params.put("screatword", "2");
            params.put("sign", "3");
            params.put("mobile", MyApplication.sp.GetMobile());
            params.put("oldpassword", mOldpwd.getText().toString());
            params.put("newpassword", mNewpwd.getText().toString());
            httpExecutor.postFormAsync(Api.ChangePassword, null, params, new HttpExecutor.HttpCallback()
            {
                @Override
                public void onSuccess(String response)
                {
                    hideLoadingDialog();
                    Log.i("登录", response);
                    JSONObject object = null;
                    try
                    {
                        object = new JSONObject(response);
                        if (object.getString("resultcode").equals("0"))
                        {
                            ToastUtils.s(AlertpwdActivity.this, "修改成功");
                            finish();
                        } else if (object.getString("resultcode").equals("1"))
                        {
                            ToastUtils.s(AlertpwdActivity.this, "无此用户");
                        } else if (object.getString("resultcode").equals("2"))
                        {
                            ToastUtils.s(AlertpwdActivity.this, "旧密码错误");
                        } else if (object.getString("resultcode").equals("3"))
                        {
                            ToastUtils.s(AlertpwdActivity.this, "保存失败");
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
}


