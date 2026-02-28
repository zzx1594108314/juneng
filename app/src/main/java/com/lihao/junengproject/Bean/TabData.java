package com.lihao.junengproject.Bean;

import androidx.fragment.app.Fragment;

public class TabData
{
    private String id;
    private String title;
    private int iconResId;
    private Fragment fragmentClass;

    // getters and setters
    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public int getIconResId()
    {
        return iconResId;
    }

    public void setIconResId(int iconResId)
    {
        this.iconResId = iconResId;
    }

    public Fragment getFragmentClass()
    {
        return fragmentClass;
    }

    public void setFragmentClass(Fragment fragmentClass)
    {
        this.fragmentClass = fragmentClass;
    }
}
