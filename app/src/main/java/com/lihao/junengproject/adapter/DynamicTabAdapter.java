package com.lihao.junengproject.adapter;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.lihao.junengproject.Bean.TabData;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DynamicTabAdapter extends FragmentStateAdapter
{
    private List<TabData> tabDataList;

    public DynamicTabAdapter(FragmentActivity fragmentActivity, List<TabData> tabDataList)
    {
        super(fragmentActivity);
        this.tabDataList = tabDataList;
    }


    @Override
    public Fragment createFragment(int position)
    {
        TabData tabData = tabDataList.get(position);
        try
        {
            return tabData.getFragmentClass();
        } catch (Exception e)
        {
            e.printStackTrace();
            return new PlaceholderFragment();
        }
    }

    @Override
    public int getItemCount()
    {
        return tabDataList.size();
    }

    /**
     * 占位Fragment
     */
    public static class PlaceholderFragment extends Fragment
    {
        @Nullable
        @Override
        public View onCreateView(LayoutInflater inflater,
                                 @Nullable ViewGroup container,
                                 @Nullable Bundle savedInstanceState)
        {
            TextView textView = new TextView(requireContext());
            textView.setText("Fragment未找到");
            textView.setGravity(Gravity.CENTER);
            return textView;
        }
    }

}
