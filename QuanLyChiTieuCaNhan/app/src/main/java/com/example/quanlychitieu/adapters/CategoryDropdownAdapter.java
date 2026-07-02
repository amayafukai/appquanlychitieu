package com.example.quanlychitieu.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.utils.CategoryIconHelper;

import java.util.List;

public class CategoryDropdownAdapter extends ArrayAdapter<String> {
    private final LayoutInflater inflater;

    public CategoryDropdownAdapter(@NonNull Context context, @NonNull List<String> categories) {
        super(context, 0, categories);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createView(position, convertView, parent, android.R.layout.simple_spinner_item);
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createView(position, convertView, parent, R.layout.item_dropdown_category);
    }

    private View createView(int position, View convertView, ViewGroup parent, int layoutRes) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(layoutRes, parent, false);
        }

        String category = getItem(position);
        ImageView icon = view.findViewById(R.id.imageViewCategoryIcon);
        View circle = view.findViewById(R.id.viewIconCircle);
        TextView text = view.findViewById(R.id.textViewCategoryName);

        if (icon != null && circle != null) {
            CategoryIconHelper.applyToView(getContext(), icon, circle, category);
        }
        if (text != null) {
            text.setText(category);
        } else if (view instanceof TextView) {
            ((TextView) view).setText(category);
        }

        return view;
    }
}
