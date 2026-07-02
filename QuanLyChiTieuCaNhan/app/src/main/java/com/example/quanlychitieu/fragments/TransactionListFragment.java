package com.example.quanlychitieu.fragments;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.appcompat.app.AlertDialog;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.activities.AddTransactionActivity;
import com.example.quanlychitieu.adapters.TransactionAdapter;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Transaction;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TransactionListFragment extends Fragment {
    private TransactionAdapter adapter;
    private View progressBar;
    private TextView textViewEmpty;
    private FirestoreHelper firestoreHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = new FirestoreHelper();

        ListView listView = view.findViewById(R.id.listViewTransactions);
        progressBar = view.findViewById(R.id.progressBar);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);
        ExtendedFloatingActionButton fab = view.findViewById(R.id.fabAddTransaction);

        adapter = new TransactionAdapter(requireContext());
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            Transaction transaction = adapter.getItem(position);
            showTransactionOptions(transaction);
        });

        fab.setOnClickListener(v ->
                startActivityForResult(new Intent(requireContext(), AddTransactionActivity.class), 100));

        loadTransactions();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == android.app.Activity.RESULT_OK) {
            loadTransactions();
        }
    }

    private void showTransactionOptions(Transaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle(transaction.getCategory())
                .setItems(new CharSequence[]{"Sửa", "Xóa"}, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(requireContext(), AddTransactionActivity.class);
                        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION, transaction);
                        startActivityForResult(intent, 100);
                    } else {
                        confirmDeleteTransaction(transaction);
                    }
                })
                .show();
    }

    private void confirmDeleteTransaction(Transaction transaction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc muốn xóa giao dịch này?")
                .setPositiveButton("Xóa", (d, w) -> deleteTransaction(transaction))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteTransaction(Transaction transaction) {
        progressBar.setVisibility(View.VISIBLE);
        new AsyncTask<Void, Void, Boolean>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground(Void... voids) {
                final boolean[] success = {false};
                final Object lock = new Object();
                firestoreHelper.deleteTransaction(transaction, new FirestoreHelper.OnDataListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        synchronized (lock) {
                            success[0] = true;
                            lock.notify();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        synchronized (lock) {
                            errorMsg = e.getMessage();
                            lock.notify();
                        }
                    }
                });
                synchronized (lock) {
                    try {
                        lock.wait(10000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                return success[0];
            }

            @Override
            protected void onPostExecute(Boolean ok) {
                progressBar.setVisibility(View.GONE);
                if (Boolean.TRUE.equals(ok)) {
                    loadTransactions();
                } else {
                    android.widget.Toast.makeText(requireContext(),
                            "Lỗi: " + (errorMsg != null ? errorMsg : "Không xóa được"),
                            android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }

    public void loadTransactions() {
        progressBar.setVisibility(View.VISIBLE);
        textViewEmpty.setVisibility(View.GONE);

        new AsyncTask<Void, Void, List<Transaction>>() {
            @Override
            protected List<Transaction> doInBackground(Void... voids) {
                final List<Transaction>[] result = new List[]{new ArrayList<>()};
                final Object lock = new Object();
                firestoreHelper.getTransactions(new FirestoreHelper.OnDataListener<List<Transaction>>() {
                    @Override
                    public void onSuccess(List<Transaction> data) {
                        synchronized (lock) {
                            result[0] = data;
                            lock.notify();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        synchronized (lock) {
                            lock.notify();
                        }
                    }
                });
                synchronized (lock) {
                    try {
                        lock.wait(10000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                return result[0];
            }

            @Override
            protected void onPostExecute(List<Transaction> list) {
                progressBar.setVisibility(View.GONE);
                if (list == null || list.isEmpty()) {
                    textViewEmpty.setVisibility(View.VISIBLE);
                } else {
                    textViewEmpty.setVisibility(View.GONE);
                }
                adapter.setTransactions(list);
            }
        }.execute();
    }

    public void applyFilter(String category, String walletId) {
        progressBar.setVisibility(View.VISIBLE);
        new AsyncTask<Void, Void, List<Transaction>>() {
            @Override
            protected List<Transaction> doInBackground(Void... voids) {
                final List<Transaction>[] result = new List[]{new ArrayList<>()};
                final Object lock = new Object();
                firestoreHelper.getTransactions(new FirestoreHelper.OnDataListener<List<Transaction>>() {
                    @Override
                    public void onSuccess(List<Transaction> data) {
                        synchronized (lock) {
                            result[0] = data;
                            lock.notify();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        synchronized (lock) {
                            lock.notify();
                        }
                    }
                });
                synchronized (lock) {
                    try {
                        lock.wait(10000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                List<Transaction> filtered = new ArrayList<>();
                for (Transaction t : result[0]) {
                    boolean match = true;
                    if (category != null && !category.isEmpty() && !category.equals("Tất cả")) {
                        match = category.equals(t.getCategory());
                    }
                    if (match && walletId != null && !walletId.isEmpty() && !walletId.equals("Tất cả")) {
                        match = walletId.equals(t.getWalletId());
                    }
                    if (match) {
                        filtered.add(t);
                    }
                }
                return filtered;
            }

            @Override
            protected void onPostExecute(List<Transaction> list) {
                progressBar.setVisibility(View.GONE);
                textViewEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.setTransactions(list);
            }
        }.execute();
    }
}
