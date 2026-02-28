package com.lihao.junengproject.Fragment;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.lihao.junengproject.R;


public class BaseTabFragment extends Fragment
{
    public ProgressDialog progressDialg = null;

    public ProgressDialog progressDialogwating = null;

    public ProgressDialog Dialg = null;

    protected String fragmentTitle;
    protected int backgroundColor;

    public BaseTabFragment() {
        // 必需的空构造函数
    }

    public static BaseTabFragment newInstance(String title, int colorResId) {
        BaseTabFragment fragment = new BaseTabFragment();
        Bundle args = new Bundle();
        args.putString("title", title);
        args.putInt("color", colorResId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            fragmentTitle = getArguments().getString("title");
            backgroundColor = getArguments().getInt("color");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_tab_content, container, false);

        TextView titleView = view.findViewById(R.id.tv_title);

        titleView.setText(fragmentTitle);

        return view;
    }

    /**
     * 显示加载Dialog
     */
    protected void showLoadingDialog()
    {
        if (progressDialg == null)
        {
            progressDialg = new ProgressDialog(getContext());
            progressDialg.setCancelable(false);
            progressDialg.setMessage("加载中...");
        }
        progressDialg.show();

    }

    /**
     * 隐藏加载Dialog
     */
    protected void hideLoadingDialog()
    {
        if (progressDialg != null)
        {
            progressDialg.dismiss();
        }
    }

    //显示等待进度条
    protected void showWaitingCmdDialog()
    {
        if (progressDialogwating == null)
        {
            progressDialogwating = new ProgressDialog(getContext());
            progressDialogwating.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialogwating.setCancelable(true);
            progressDialogwating.setIndeterminate(false);
            progressDialogwating.setMessage("等待设备响应...");

        }
        progressDialogwating.show();

    }

    //隐藏等待进度条
    protected void hideWaitingDialog()
    {
        if (progressDialogwating != null)
        {
            progressDialogwating.dismiss();
        }
    }

    /**
     * 显示加载Dialog
     */
    protected void showStringLoadingDialog(String s)
    {
        if (Dialg == null)
        {
            Dialg = new ProgressDialog(getContext());
            Dialg.setCancelable(false);
            Dialg.setMessage(s);
        }
        Dialg.show();

    }

    /**
     * 隐藏加载Dialog
     */
    protected void hideStringLoadingDialog()
    {
        if (Dialg != null)
        {
            Dialg.dismiss();
        }
    }

    public void showStringToastMsg(String msg)
    {
        Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
