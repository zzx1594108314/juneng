package com.lihao.junengproject.Util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TimeUtil
{
    /**
     * 时间蹉转时间
     * @param timestamp
     * @return
     */
    public static String getTimeFromTimeStamp(long timestamp)
    {
        try
        {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = new Date(timestamp);
            return dateFormat.format(date);
        }catch (Exception e)
        {
            e.printStackTrace();
        }
        return "";
    }
}
