package com.example.quanlychitieu.activities;

import android.app.DatePickerDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.AppConstants;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {
    private RadioGroup radioGroupType;
    private EditText editTextAmount, editTextNote;
    private Spinner spinnerCategory, spinnerWallet;
    private Button buttonDate, buttonSave;

    private final Calendar selectedDate = Calendar.getInstance();
    private List<Wallet> wallets = new ArrayList<>();
    private FirestoreHelper firestoreHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        firestoreHelper = new FirestoreHelper();
        radioGroupType = findViewById(R.id.radioGroupType);
        editTextAmount = findViewById(R.id.editTextAmount);
        editTextNote = findViewById(R.id.editTextNote);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerWallet = findViewById(R.id.spinnerWallet);
        buttonDate = findViewById(R.id.buttonDate);
        buttonSave = findViewById(R.id.buttonSave);

        updateCategorySpinner();
        updateDateButton();

        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> updateCategorySpinner());
        buttonDate.setOnClickListener(v -> showDatePicker());
        buttonSave.setOnClickListener(v -> saveTransaction());

        loadWallets();
    }

    private void updateCategorySpinner() {
        boolean isIncome = radioGroupType.getCheckedRadioButtonId() == R.id.radioIncome;
        String[] categories = isIncome ? AppConstants.INCOME_CATEGORIES : AppConstants.EXPENSE_CATEGORIES;
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);
    }

    private void updateDateButton() {
        buttonDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d",
                selectedDate.get(Calendar.DAY_OF_MONTH),
                selectedDate.get(Calendar.MONTH) + 1,
                selectedDate.get(Calendar.YEAR)));
    }

    private void showDatePicker() {
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    updateDateButton();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadWallets() {
        new AsyncTask<Void, Void, List<Wallet>>() {
            private Exception error;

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
                            error = e;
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
                wallets = list != null ? list : new ArrayList<>();
                if (wallets.isEmpty()) {
                    Toast.makeText(AddTransactionActivity.this,
                            "Hãy tạo ví trước khi thêm giao dịch!", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                List<String> names = new ArrayList<>();
                for (Wallet w : wallets) {
                    names.add(w.getName() + " (" + w.getType() + ")");
                }
                spinnerWallet.setAdapter(new ArrayAdapter<>(AddTransactionActivity.this,
                        android.R.layout.simple_spinner_dropdown_item, names));
            }
        }.execute();
    }

    private void saveTransaction() {
        String amountStr = editTextAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số tiền!", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (wallets.isEmpty()) {
            Toast.makeText(this, "Chưa có ví nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isIncome = radioGroupType.getCheckedRadioButtonId() == R.id.radioIncome;
        String type = isIncome ? AppConstants.TYPE_INCOME : AppConstants.TYPE_EXPENSE;
        String category = spinnerCategory.getSelectedItem().toString();
        String note = editTextNote.getText().toString().trim();
        Wallet wallet = wallets.get(spinnerWallet.getSelectedItemPosition());

        Transaction transaction = new Transaction(null, amount, type, category, note,
                selectedDate.getTime(), wallet.getId());

        buttonSave.setEnabled(false);
        new AsyncTask<Transaction, Void, Boolean>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground(Transaction... params) {
                final boolean[] success = {false};
                final Object lock = new Object();
                firestoreHelper.addTransaction(params[0], new FirestoreHelper.OnDataListener<Void>() {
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
                buttonSave.setEnabled(true);
                if (Boolean.TRUE.equals(ok)) {
                    Toast.makeText(AddTransactionActivity.this, "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddTransactionActivity.this,
                            "Lỗi: " + (errorMsg != null ? errorMsg : "Không lưu được"), Toast.LENGTH_SHORT).show();
                }
            }
        }.execute(transaction);
    }
}
