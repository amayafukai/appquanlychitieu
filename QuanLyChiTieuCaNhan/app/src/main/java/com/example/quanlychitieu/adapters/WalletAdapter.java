package com.example.quanlychitieu.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.CategoryIconHelper;
import com.example.quanlychitieu.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class WalletAdapter extends BaseAdapter {
    private final Context context;
    private final List<Wallet> wallets;

    public WalletAdapter(Context context) {
        this.context = context;
        this.wallets = new ArrayList<>();
    }

    public void setWallets(List<Wallet> list) {
        wallets.clear();
        if (list != null) {
            wallets.addAll(list);
        }
        notifyDataSetChanged();
    }

    public List<Wallet> getWallets() {
        return wallets;
    }

    @Override
    public int getCount() {
        return wallets.size();
    }

    @Override
    public Wallet getItem(int position) {
        return wallets.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_wallet, parent, false);
            holder = new ViewHolder();
            holder.iconCircle = convertView.findViewById(R.id.viewWalletIconCircle);
            holder.imageViewIcon = convertView.findViewById(R.id.imageViewWalletIcon);
            holder.tvName = convertView.findViewById(R.id.textViewWalletName);
            holder.tvType = convertView.findViewById(R.id.textViewWalletType);
            holder.tvBalance = convertView.findViewById(R.id.textViewWalletBalance);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Wallet w = getItem(position);
        holder.tvName.setText(w.getName());
        holder.tvType.setText(w.getType());
        holder.tvBalance.setText(CurrencyUtils.format(w.getBalance()));

        int iconRes = CategoryIconHelper.getWalletIcon(w.getType());
        holder.imageViewIcon.setImageResource(iconRes);
        ImageViewCompat.setImageTintList(holder.imageViewIcon,
                ContextCompat.getColorStateList(context, R.color.primary));
        holder.iconCircle.setBackgroundResource(R.drawable.bg_icon_circle);
        holder.iconCircle.getBackground().setTint(
                ContextCompat.getColor(context, R.color.primary_container));

        return convertView;
    }

    static class ViewHolder {
        View iconCircle;
        ImageView imageViewIcon;
        TextView tvName;
        TextView tvType;
        TextView tvBalance;
    }
}
