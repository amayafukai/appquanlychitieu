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
import com.example.quanlychitieu.activities.AddWalletActivity;
import com.example.quanlychitieu.adapters.WalletAdapter;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Wallet;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class WalletListFragment extends Fragment {
    private WalletAdapter adapter;
    private ProgressBar progressBar;
    private TextView textViewEmpty;
    private FirestoreHelper firestoreHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wallet_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firestoreHelper = new FirestoreHelper();

        ListView listView = view.findViewById(R.id.listViewWallets);
        progressBar = view.findViewById(R.id.progressBar);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);
        FloatingActionButton fab = view.findViewById(R.id.fabAddWallet);

        adapter = new WalletAdapter(requireContext());
        listView.setAdapter(adapter);

        fab.setOnClickListener(v ->
                startActivityForResult(new Intent(requireContext(), AddWalletActivity.class), 101));

        loadWallets();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == android.app.Activity.RESULT_OK) {
            loadWallets();
        }
    }

    private void loadWallets() {
        progressBar.setVisibility(View.VISIBLE);
        new AsyncTask<Void, Void, List<Wallet>>() {
            @Override
            protected List<Wallet> doInBackground(Void... voids) {
                final List<Wallet>[] result = new List[]{new ArrayList<>()};
                final Object lock = new Object();
                firestoreHelper.getWallets(new FirestoreHelper.OnDataListener<List<Wallet>>() {
                    @Override
                    public void onSuccess(List<Wallet> data) {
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
            protected void onPostExecute(List<Wallet> list) {
                progressBar.setVisibility(View.GONE);
                textViewEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.setWallets(list);
            }
        }.execute();
    }
}
