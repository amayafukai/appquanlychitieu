package com.example.quanlychitieu.utils;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.quanlychitieu.R;

public final class CategoryIconHelper {

    public static class CategoryStyle {
        public final int iconRes;
        public final int backgroundColorRes;
        public final int iconTintRes;

        public CategoryStyle(int iconRes, int backgroundColorRes, int iconTintRes) {
            this.iconRes = iconRes;
            this.backgroundColorRes = backgroundColorRes;
            this.iconTintRes = iconTintRes;
        }
    }

    private CategoryIconHelper() {}

    public static CategoryStyle getStyle(String category) {
        if (category == null) {
            return otherStyle();
        }
        switch (category) {
            case "Ăn uống":
                return new CategoryStyle(R.drawable.ic_cat_food, R.color.cat_food_bg, R.color.cat_food_icon);
            case "Di chuyển":
                return new CategoryStyle(R.drawable.ic_cat_transport, R.color.cat_transport_bg, R.color.cat_transport_icon);
            case "Mua sắm":
                return new CategoryStyle(R.drawable.ic_cat_shopping, R.color.cat_shopping_bg, R.color.cat_shopping_icon);
            case "Nhà ở & Hóa đơn":
                return new CategoryStyle(R.drawable.ic_cat_home, R.color.cat_home_bg, R.color.cat_home_icon);
            case "Giải trí":
                return new CategoryStyle(R.drawable.ic_cat_entertainment, R.color.cat_entertainment_bg, R.color.cat_entertainment_icon);
            case "Sức khỏe":
                return new CategoryStyle(R.drawable.ic_cat_health, R.color.cat_health_bg, R.color.cat_health_icon);
            case "Giáo dục":
                return new CategoryStyle(R.drawable.ic_cat_education, R.color.cat_education_bg, R.color.cat_education_icon);
            case "Lương":
                return new CategoryStyle(R.drawable.ic_cat_salary, R.color.cat_salary_bg, R.color.cat_salary_icon);
            case "Thưởng":
                return new CategoryStyle(R.drawable.ic_cat_bonus, R.color.cat_bonus_bg, R.color.cat_bonus_icon);
            case "Thu nhập khác":
                return new CategoryStyle(R.drawable.ic_cat_income_other, R.color.cat_income_other_bg, R.color.cat_income_other_icon);
            case "Khác":
            default:
                return otherStyle();
        }
    }

    private static CategoryStyle otherStyle() {
        return new CategoryStyle(R.drawable.ic_cat_other, R.color.cat_other_bg, R.color.cat_other_icon);
    }

    public static void applyToView(Context context, ImageView iconView, View circleView, String category) {
        CategoryStyle style = getStyle(category);
        iconView.setImageResource(style.iconRes);
        ImageViewCompat.setImageTintList(iconView,
                ContextCompat.getColorStateList(context, style.iconTintRes));
        circleView.setBackgroundResource(R.drawable.bg_icon_circle);
        if (circleView.getBackground() != null) {
            circleView.getBackground().setTint(ContextCompat.getColor(context, style.backgroundColorRes));
        }
    }

    public static int getWalletIcon(String walletType) {
        if (AppConstants.WALLET_BANK.equals(walletType)) {
            return R.drawable.ic_wallet_bank;
        }
        return R.drawable.ic_wallet_cash;
    }
}
