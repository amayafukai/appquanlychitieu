package com.example.quanlychitieu;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.example.quanlychitieu.activities.AccountActivity;
import com.example.quanlychitieu.activities.AddTransactionActivity;
import com.example.quanlychitieu.activities.LoginActivity;
import com.example.quanlychitieu.fragments.ReportFragment;
import com.example.quanlychitieu.fragments.TransactionListFragment;
import com.example.quanlychitieu.fragments.WalletListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private TransactionListFragment transactionListFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        transactionListFragment = new TransactionListFragment();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, transactionListFragment)
                .commit();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment;
            int id = item.getItemId();
            if (id == R.id.nav_transactions) {
                if (transactionListFragment == null) {
                    transactionListFragment = new TransactionListFragment();
                }
                selectedFragment = transactionListFragment;
            } else if (id == R.id.nav_wallets) {
                selectedFragment = new WalletListFragment();
            } else if (id == R.id.nav_reports) {
                selectedFragment = new ReportFragment();
            } else {
                return false;
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit();
            return true;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            startActivity(new Intent(this, AddTransactionActivity.class));
            return true;
        }
        if (id == R.id.action_filter) {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (current instanceof TransactionListFragment) {
                showTransactionFilterDialog((TransactionListFragment) current);
            } else if (current instanceof ReportFragment) {
                // ReportFragment has its own filter button
            }
            return true;
        }
        if (id == R.id.action_account) {
            startActivity(new Intent(this, AccountActivity.class));
            return true;
        }
        if (id == R.id.action_logout) {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (transactionListFragment != null && transactionListFragment.isAdded()) {
            transactionListFragment.loadTransactions();
        }
    }

    private void showTransactionFilterDialog(TransactionListFragment fragment) {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_filter, null);
        android.widget.Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerFilterCategory);
        android.widget.Spinner spinnerWallet = dialogView.findViewById(R.id.spinnerFilterWallet);

        java.util.List<String> categories = new java.util.ArrayList<>();
        categories.add("Tất cả");
        for (String c : com.example.quanlychitieu.utils.AppConstants.EXPENSE_CATEGORIES) {
            categories.add(c);
        }
        for (String c : com.example.quanlychitieu.utils.AppConstants.INCOME_CATEGORIES) {
            categories.add(c);
        }
        spinnerCategory.setAdapter(new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        com.example.quanlychitieu.firebase.FirestoreHelper helper = new com.example.quanlychitieu.firebase.FirestoreHelper();
        helper.getWallets(new com.example.quanlychitieu.firebase.FirestoreHelper.OnDataListener<java.util.List<com.example.quanlychitieu.models.Wallet>>() {
            @Override
            public void onSuccess(java.util.List<com.example.quanlychitieu.models.Wallet> wallets) {
                java.util.List<String> names = new java.util.ArrayList<>();
                java.util.List<String> ids = new java.util.ArrayList<>();
                names.add("Tất cả");
                ids.add("Tất cả");
                if (wallets != null) {
                    for (com.example.quanlychitieu.models.Wallet w : wallets) {
                        names.add(w.getName());
                        ids.add(w.getId());
                    }
                }
                spinnerWallet.setAdapter(new android.widget.ArrayAdapter<>(MainActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, names));

                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Lọc giao dịch")
                        .setView(dialogView)
                        .setPositiveButton("Áp dụng", (d, w) -> {
                            String category = spinnerCategory.getSelectedItem().toString();
                            int idx = spinnerWallet.getSelectedItemPosition();
                            String walletId = ids.get(idx);
                            fragment.applyFilter(category, walletId);
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }

            @Override
            public void onFailure(Exception e) {
                // still show dialog without wallets
            }
        });
    }
}
