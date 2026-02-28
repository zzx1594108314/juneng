package com.lihao.junengproject.adapter;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.lihao.junengproject.Bean.BoilersPara;
import com.lihao.junengproject.R;
import com.lihao.junengproject.dialog.CustomDialog;
import com.wby.utility.ToastUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SetDataAdapter extends BaseAdapter
{
    private Context mContext;

    private ViewHolder holder;

    private static ProgressDialog progressDialg = null;

    private List<BoilersPara> list = new ArrayList<>();

    private String mDevice;

    private String mSerialnumber;

    private String mApikey;

    private int time = 0;

    private boolean isRun = true;

    private SendPointLister mLister;

    public SetDataAdapter(Context context, SendPointLister lister)
    {
        mContext = context;
        mLister = lister;
    }

    @Override
    public int getCount()
    {
        return list == null ? 0 : list.size();
    }

    @Override
    public BoilersPara getItem(int position)
    {
        return list != null ? list.get(position) : null;
    }

    @Override
    public long getItemId(int position)
    {
        return position;
    }

    @Override
    public View getView(int i, View convertView, ViewGroup parent)
    {
        if (convertView == null)
        {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.set_data_item_layout, parent, false);
            holder = new ViewHolder();
            holder.titleTv = convertView.findViewById(R.id.txt_para);
            holder.subTitleTv = convertView.findViewById(R.id.txt_num);
            holder.checkBox = convertView.findViewById(R.id.btn_para);
            holder.unitTv = convertView.findViewById(R.id.paraunit);
            holder.layout = convertView.findViewById(R.id.ll_num);
            holder.line = convertView.findViewById(R.id.line);
            convertView.setTag(holder);
        } else
        {
            holder = (ViewHolder) convertView.getTag();
        }

        if (list != null)
        {
            if (list.get(i).getKind().equals("4") && list.get(i).getVisiable().equals("1"))
            {
                holder.layout.setVisibility(View.GONE);
                holder.checkBox.setVisibility(View.VISIBLE);
                if (list.get(i).getValue().equals("0"))
                {
                    holder.checkBox.setChecked(false);
                    Log.i("GUANBI", "0");
                }
                else
                {
                    holder.checkBox.setChecked(true);
                    Log.i("KAIQI", "255");
                }
            }
            else if (list.get(i).getKind().equals("3") && list.get(i).getVisiable().equals("1"))
            {
                holder.layout.setVisibility(View.VISIBLE);
                holder.checkBox.setVisibility(View.GONE);
                holder.unitTv.setText(list.get(i).getUnit());
                holder.subTitleTv.setText(list.get(i).getValue());
//                if (!"1".equals(list.get(i).getBeiShu()))
//                {
//                    try
//                    {
//                        double num = div(list.get(i).getValue(), list.get(i).getBeiShu());
//                        holder.subTitleTv.setText(String.valueOf(num));
//                    }
//                    catch (Exception e)
//                    {
//                        Log.e("Operatingconditions", e.toString());
//                    }
//                }
//                else
//                {
//                    holder.subTitleTv.setText(list.get(i).getValue());
//                }

            }
            holder.titleTv.setText(list.get(i).getName());
//            showLine(i, holder);

            holder.layout.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    isRun = false;
                    showDialog(i, holder);
                }
            });
            holder.checkBox.setOnClickListener(new View.OnClickListener()
            {
                @Override
                public void onClick(View view)
                {
                    Intent intent = new Intent("com.broadcast.issend");
                    intent.putExtra("issend", true);
                    mContext.sendBroadcast(intent);
//                showLoadingDialog();
                    int index = hexToInt(list.get(i).getAddr_int());
                    int x =  holder.checkBox.isChecked() ? 255 : 0;
                    String xx = "" + x;

                    String addr = list.get(i).getAddr();
                    String key = addr.substring(1);
//                    mLister.sendChange(40960+Integer.parseInt(key), x, addr);
                }
            });
        }


        return convertView;
    }

    static class ViewHolder
    {
        private TextView titleTv;
        private TextView subTitleTv;
        private CheckBox checkBox;
        private TextView unitTv;
        private LinearLayout layout;
        private View line;
    }

    public void setData(List<BoilersPara> paras, String device, String ismqtt, String apikey, String serialnumber)
    {
        if (isRun)
        {
            list.clear();
            list.addAll(paras);
            mDevice = device;
            mApikey = apikey;
            mSerialnumber = serialnumber;
            notifyDataSetChanged();
        }
    }

    private void showDialog(int i, ViewHolder viewHolder)
    {
        //dialog参数设置
        final CustomDialog dialog = new CustomDialog(mContext);
        final EditText editText = (EditText) dialog.getEditText();//方法在CustomDialog中实现
        editText.setInputType(8194);
        dialog.setTitle("修改参数");
        dialog.setSubTitle(list.get(i).getName());
        dialog.setOnPositiveListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                if (editText.getText().toString().equals(""))
                {
                    ToastUtil.showToast(mContext, "参数未作修改，请修改后再操作！");
                    dialog.dismiss();
                    return;
                }
                Intent intent = new Intent("com.broadcast.issend");
                intent.putExtra("issend", true);
                mContext.sendBroadcast(intent);
                int point = 0;
                String multiple = list.get(i).getBeiShu();
                float input = Float.parseFloat(editText.getText().toString());
                int str;
//                if (!"1".equals(multiple))
//                {
//                    str = (int) (input * Integer.parseInt(multiple));
//                }
//                else
//                {
//                    str = (int) input;
//                }

                if (!editText.getText().toString().equals(viewHolder.subTitleTv.getText().toString()))
                {
                    viewHolder.subTitleTv.setText(editText.getText());
                    int index = hexToInt(list.get(i).getAddr_int());
                    String addr = list.get(i).getAddr();
                    String key = addr.substring(1);
                    mLister.sendChange(36864+Integer.parseInt(key), input, addr);
//                    mLister.sendChange(36864+Integer.parseInt(key), str, addr);
                }
                else
                {
                    isRun = true;
                    ToastUtil.showToast(mContext, "参数未作修改，请修改后再操作！");
                }

                dialog.dismiss();
            }
        });
        dialog.setOnNegativeListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isRun = true;
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    private void showLine(int position, ViewHolder viewHolder)
    {
        if (position == list.size() - 1)
        {
            viewHolder.line.setVisibility(View.GONE);
        }
        else
        {
            viewHolder.line.setVisibility(View.VISIBLE);
        }
    }

    public void setIsRun(boolean run)
    {
        isRun = run;
    }


    private Double div(String num, String multiple)
    {
        BigDecimal b1 = new BigDecimal(num);
        BigDecimal b2 = new BigDecimal(multiple);
        return b1.divide(b2, 2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    private int hexToInt(String hex)
    {
        int dec = Integer.parseInt(hex, 16);
        return dec;
    }


    public interface SendPointLister
    {
        void sendChange(int addr, float value, String addrStr);
    }
}
