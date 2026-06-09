package com.example.quanlychitieu.fragments;

import android.app.AlertDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.AppConstants;
import com.example.quanlychitieu.utils.CurrencyUtils;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportFragment extends Fragment {
    private TextView textViewTotalIncome, textViewTotalExpense;
    private PieChart pieChart;
    private ProgressBar progressBar;
    private Spinner spinnerMonth, spinnerYear;
    private FirestoreHelper firestoreHelper;
    private List<Transaction> allTransactions = new ArrayList<>();
    private List<Wallet> allWallets = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = new FirestoreHelper();

        textViewTotalIncome = view.findViewById(R.id.textViewTotalIncome);
        textViewTotalExpense = view.findViewById(R.id.textViewTotalExpense);
        pieChart = view.findViewById(R.id.pieChart);
        progressBar = view.findViewById(R.id.progressBar);
        spinnerMonth = view.findViewById(R.id.spinnerMonth);
        spinnerYear = view.findViewById(R.id.spinnerYear);
        Button buttonRefresh = view.findViewById(R.id.buttonRefresh);
        Button buttonFilter = view.findViewById(R.id.buttonFilter);

        setupMonthYearSpinners();
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setCenterText("Chi tiêu\ntheo danh mục");

        buttonRefresh.setOnClickListener(v -> loadData());
        buttonFilter.setOnClickListener(v -> showFilterDialog());

        loadData();
    }

    private void setupMonthYearSpinners() {
        String[] months = new String[12];
        for (int i = 0; i < 12; i++) {
            months[i] = "Tháng " + (i + 1);
        }
        spinnerMonth.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, months));
        spinnerMonth.setSelection(Calendar.getInstance().get(Calendar.MONTH));

        int year = Calendar.getInstance().get(Calendar.YEAR);
        String[] years = {String.valueOf(year - 1), String.valueOf(year), String.valueOf(year + 1)};
        spinnerYear.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, years));
        spinnerYear.setSelection(1);
    }

    private void loadData() {
        progressBar.setVisibility(View.VISIBLE);
        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected Boolean doInBackground(Void... voids) {
                final Object lock = new Object();
                final boolean[] done = {false};

                firestoreHelper.getTransactions(new FirestoreHelper.OnDataListener<List<Transaction>>() {
                    @Override
                    public void onSuccess(List<Transaction> data) {
                        allTransactions = data != null ? data : new ArrayList<>();
                        firestoreHelper.getWallets(new FirestoreHelper.OnDataListener<List<Wallet>>() {
                            @Override
                            public void onSuccess(List<Wallet> walletData) {
                                allWallets = walletData != null ? walletData : new ArrayList<>();
                                synchronized (lock) {
                                    done[0] = true;
                                    lock.notify();
                                }
                            }

                            @Override
                            public void onFailure(Exception e) {
                                synchronized (lock) {
                                    done[0] = true;
                                    lock.notify();
                                }
                            }
                        });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        synchronized (lock) {
                            done[0] = true;
                            lock.notify();
                        }
                    }
                });

                synchronized (lock) {
                    try {
                        lock.wait(15000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                return done[0];
            }

            @Override
            protected void onPostExecute(Boolean ok) {
                progressBar.setVisibility(View.GONE);
                updateReport(null, null);
            }
        }.execute();
    }

    private void updateReport(String filterCategory, String filterWalletId) {
        int month = spinnerMonth.getSelectedItemPosition() + 1;
        int year = Integer.parseInt(spinnerYear.getSelectedItem().toString());

        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> expenseByCategory = new HashMap<>();

        for (Transaction t : allTransactions) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(t.getDate());
            if (cal.get(Calendar.MONTH) + 1 != month || cal.get(Calendar.YEAR) != year) {
                continue;
            }
            if (filterCategory != null && !filterCategory.isEmpty() && !filterCategory.equals("Tất cả")
                    && !filterCategory.equals(t.getCategory())) {
                continue;
            }
            if (filterWalletId != null && !filterWalletId.isEmpty() && !filterWalletId.equals("Tất cả")
                    && !filterWalletId.equals(t.getWalletId())) {
                continue;
            }

            if (AppConstants.TYPE_INCOME.equals(t.getType())) {
                totalIncome += t.getAmount();
            } else {
                totalExpense += t.getAmount();
                expenseByCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }

        textViewTotalIncome.setText("Tổng thu: " + CurrencyUtils.format(totalIncome));
        textViewTotalExpense.setText("Tổng chi: " + CurrencyUtils.format(totalExpense));

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : expenseByCategory.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("Không có chi tiêu trong tháng này");
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        PieData pieData = new PieData(dataSet);
        pieChart.setData(pieData);
        pieChart.invalidate();
    }

    private void showFilterDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filter, null);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerFilterCategory);
        Spinner spinnerWallet = dialogView.findViewById(R.id.spinnerFilterWallet);

        List<String> categories = new ArrayList<>();
        categories.add("Tất cả");
        for (String c : AppConstants.EXPENSE_CATEGORIES) {
            categories.add(c);
        }
        spinnerCategory.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, categories));

        List<String> walletNames = new ArrayList<>();
        walletNames.add("Tất cả");
        List<String> walletIds = new ArrayList<>();
        walletIds.add("Tất cả");
        for (Wallet w : allWallets) {
            walletNames.add(w.getName());
            walletIds.add(w.getId());
        }
        spinnerWallet.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, walletNames));

        new AlertDialog.Builder(requireContext())
                .setTitle("Lọc thống kê")
                .setView(dialogView)
                .setPositiveButton("Áp dụng", (d, w) -> {
                    String category = spinnerCategory.getSelectedItem().toString();
                    int walletIndex = spinnerWallet.getSelectedItemPosition();
                    String walletId = walletIds.get(walletIndex);
                    updateReport(category, walletId);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
