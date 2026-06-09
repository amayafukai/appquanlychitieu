package com.example.quanlychitieu.fragments;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.activities.AddTransactionActivity;
import com.example.quanlychitieu.adapters.TransactionAdapter;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Transaction;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TransactionListFragment extends Fragment {
    private TransactionAdapter adapter;
    private ProgressBar progressBar;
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
        FloatingActionButton fab = view.findViewById(R.id.fabAddTransaction);

        adapter = new TransactionAdapter(requireContext());
        listView.setAdapter(adapter);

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
