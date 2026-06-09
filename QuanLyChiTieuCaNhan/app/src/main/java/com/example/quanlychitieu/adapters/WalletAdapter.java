package com.example.quanlychitieu.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.models.Wallet;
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
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_wallet, parent, false);
        }

        Wallet w = getItem(position);
        TextView tvName = convertView.findViewById(R.id.textViewWalletName);
        TextView tvType = convertView.findViewById(R.id.textViewWalletType);
        TextView tvBalance = convertView.findViewById(R.id.textViewWalletBalance);

        tvName.setText(w.getName());
        tvType.setText(w.getType());
        tvBalance.setText(CurrencyUtils.format(w.getBalance()));

        return convertView;
    }
}
