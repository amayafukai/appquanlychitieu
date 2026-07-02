package com.example.quanlychitieu.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.utils.CategoryIconHelper;
import com.example.quanlychitieu.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class TopExpenseAdapter extends BaseAdapter {
    private final Context context;
    private final List<Transaction> expenses;

    public TopExpenseAdapter(Context context) {
        this.context = context;
        this.expenses = new ArrayList<>();
    }

    public void setExpenses(List<Transaction> list) {
        expenses.clear();
        if (list != null) {
            expenses.addAll(list);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return expenses.size();
    }

    @Override
    public Transaction getItem(int position) {
        return expenses.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_top_expense, parent, false);
            holder = new ViewHolder();
            holder.textViewRank = convertView.findViewById(R.id.textViewRank);
            holder.iconCircle = convertView.findViewById(R.id.viewIconCircle);
            holder.imageViewCategory = convertView.findViewById(R.id.imageViewCategory);
            holder.textViewCategory = convertView.findViewById(R.id.textViewCategory);
            holder.textViewNote = convertView.findViewById(R.id.textViewNote);
            holder.textViewAmount = convertView.findViewById(R.id.textViewAmount);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Transaction t = getItem(position);
        holder.textViewRank.setText(String.valueOf(position + 1));
        holder.textViewCategory.setText(t.getCategory());
        holder.textViewNote.setText(t.getNote() != null && !t.getNote().isEmpty() ? t.getNote() : "—");
        holder.textViewAmount.setText(CurrencyUtils.format(t.getAmount()));
        CategoryIconHelper.applyToView(context, holder.imageViewCategory, holder.iconCircle, t.getCategory());

        return convertView;
    }

    static class ViewHolder {
        TextView textViewRank;
        View iconCircle;
        ImageView imageViewCategory;
        TextView textViewCategory;
        TextView textViewNote;
        TextView textViewAmount;
    }
}
