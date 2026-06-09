package com.example.quanlychitieu.activities;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.AppConstants;

public class AddWalletActivity extends AppCompatActivity {
    private EditText editTextName, editTextBalance;
    private Spinner spinnerType;
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_wallet);

        firestoreHelper = new FirestoreHelper();
        editTextName = findViewById(R.id.editTextWalletName);
        editTextBalance = findViewById(R.id.editTextInitialBalance);
        spinnerType = findViewById(R.id.spinnerWalletType);
        Button buttonSave = findViewById(R.id.buttonSaveWallet);

        String[] types = {AppConstants.WALLET_CASH, AppConstants.WALLET_BANK};
        spinnerType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));

        buttonSave.setOnClickListener(v -> saveWallet());
    }

    private void saveWallet() {
        String name = editTextName.getText().toString().trim();
        String balanceStr = editTextBalance.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên ví!", Toast.LENGTH_SHORT).show();
            return;
        }

        double balance = 0;
        if (!balanceStr.isEmpty()) {
            try {
                balance = Double.parseDouble(balanceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Số dư không hợp lệ!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String type = spinnerType.getSelectedItem().toString();
        Wallet wallet = new Wallet(null, name, balance, type);

        new AsyncTask<Wallet, Void, Boolean>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground(Wallet... params) {
                final boolean[] success = {false};
                final Object lock = new Object();
                firestoreHelper.addWallet(params[0], new FirestoreHelper.OnDataListener<Void>() {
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
                if (Boolean.TRUE.equals(ok)) {
                    Toast.makeText(AddWalletActivity.this, "Đã tạo ví!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddWalletActivity.this,
                            "Lỗi: " + (errorMsg != null ? errorMsg : "Không lưu được"), Toast.LENGTH_SHORT).show();
                }
            }
        }.execute(wallet);
    }
}
