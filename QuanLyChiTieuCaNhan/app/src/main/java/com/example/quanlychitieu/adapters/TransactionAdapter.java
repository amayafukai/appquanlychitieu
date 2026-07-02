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
import com.example.quanlychitieu.utils.AppConstants;
import com.example.quanlychitieu.utils.CategoryIconHelper;
import com.example.quanlychitieu.utils.CurrencyUtils;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends BaseAdapter {
    private final Context context;
    private final List<Transaction> transactions;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public TransactionAdapter(Context context) {
        this.context = context;
        this.transactions = new ArrayList<>();
    }

    public void setTransactions(List<Transaction> list) {
        transactions.clear();
        if (list != null) {
            transactions.addAll(list);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return transactions.size();
    }

    @Override
    public Transaction getItem(int position) {
        return transactions.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
            holder = new ViewHolder();
            holder.card = convertView.findViewById(R.id.cardTransaction);
            holder.iconCircle = convertView.findViewById(R.id.viewIconCircle);
            holder.imageViewType = convertView.findViewById(R.id.imageViewType);
            holder.textViewCategory = convertView.findViewById(R.id.textViewCategory);
            holder.textViewNote = convertView.findViewById(R.id.textViewNote);
            holder.textViewDate = convertView.findViewById(R.id.textViewDate);
            holder.textViewAmount = convertView.findViewById(R.id.textViewAmount);
            holder.textViewTypeBadge = convertView.findViewById(R.id.textViewTypeBadge);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Transaction t = getItem(position);
        boolean isIncome = AppConstants.TYPE_INCOME.equals(t.getType());

        CategoryIconHelper.applyToView(context, holder.imageViewType, holder.iconCircle, t.getCategory());
        holder.textViewCategory.setText(t.getCategory());
        holder.textViewNote.setText(t.getNote() != null && !t.getNote().isEmpty() ? t.getNote() : "—");
        holder.textViewDate.setText(dateFormat.format(t.getDate()));

        String prefix = isIncome ? "+" : "−";
        holder.textViewAmount.setText(prefix + CurrencyUtils.format(t.getAmount()));
        holder.textViewAmount.setTextColor(context.getColor(isIncome ? R.color.income_green : R.color.expense_red));

        holder.textViewTypeBadge.setText(isIncome ? "Thu" : "Chi");
        holder.textViewTypeBadge.setTextColor(context.getColor(isIncome ? R.color.income_green : R.color.expense_red));
        holder.textViewTypeBadge.setBackgroundResource(isIncome ? R.drawable.bg_badge_income : R.drawable.bg_badge_expense);

        return convertView;
    }

    static class ViewHolder {
        MaterialCardView card;
        View iconCircle;
        ImageView imageViewType;
        TextView textViewCategory;
        TextView textViewNote;
        TextView textViewDate;
        TextView textViewAmount;
        TextView textViewTypeBadge;
    }
}
