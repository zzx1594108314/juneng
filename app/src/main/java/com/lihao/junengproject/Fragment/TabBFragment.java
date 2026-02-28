package com.lihao.junengproject.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.lihao.junengproject.R;

public class TabBFragment extends BaseTabFragment
{
    private static TabBFragment fragment;

    public TabBFragment()
    {
    }

    public static TabBFragment newInstance()
    {
        fragment = new TabBFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_b_boiler, container, false);
        return view;
    }
}
