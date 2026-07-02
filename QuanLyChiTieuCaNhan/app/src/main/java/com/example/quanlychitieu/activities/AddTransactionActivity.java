package com.example.quanlychitieu.activities;

import android.app.DatePickerDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.R;
import com.example.quanlychitieu.adapters.CategoryDropdownAdapter;
import com.example.quanlychitieu.firebase.FirestoreHelper;
import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.AppConstants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {
    public static final String EXTRA_TRANSACTION = "extra_transaction";

    private MaterialButtonToggleGroup toggleGroupType;
    private EditText editTextAmount, editTextNote;
    private Spinner spinnerCategory, spinnerWallet;
    private MaterialButton buttonDate, buttonSave, buttonDelete;

    private final Calendar selectedDate = Calendar.getInstance();
    private List<Wallet> wallets = new ArrayList<>();
    private FirestoreHelper firestoreHelper;
    private Transaction originalTransaction;
    private boolean isEditMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        firestoreHelper = new FirestoreHelper();
        toggleGroupType = findViewById(R.id.toggleGroupType);
        editTextAmount = findViewById(R.id.editTextAmount);
        editTextNote = findViewById(R.id.editTextNote);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerWallet = findViewById(R.id.spinnerWallet);
        buttonDate = findViewById(R.id.buttonDate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonDelete = findViewById(R.id.buttonDelete);

        originalTransaction = (Transaction) getIntent().getSerializableExtra(EXTRA_TRANSACTION);
        isEditMode = originalTransaction != null;

        if (isEditMode) {
            setTitle("Sửa giao dịch");
            buttonSave.setText("Cập nhật");
            buttonDelete.setVisibility(View.VISIBLE);
            fillForm(originalTransaction);
        }

        updateCategorySpinner();
        updateDateButton();

        toggleGroupType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            String currentCategory = spinnerCategory.getSelectedItem() != null
                    ? spinnerCategory.getSelectedItem().toString() : null;
            updateCategorySpinner();
            selectCategoryIfExists(currentCategory);
        });
        buttonDate.setOnClickListener(v -> showDatePicker());
        buttonSave.setOnClickListener(v -> saveTransaction());
        buttonDelete.setOnClickListener(v -> confirmDelete());

        loadWallets();
    }

    private void fillForm(Transaction t) {
        if (AppConstants.TYPE_INCOME.equals(t.getType())) {
            toggleGroupType.check(R.id.radioIncome);
        } else {
            toggleGroupType.check(R.id.radioExpense);
        }
        editTextAmount.setText(String.valueOf((long) t.getAmount() == t.getAmount()
                ? (long) t.getAmount() : t.getAmount()));
        editTextNote.setText(t.getNote());
        selectedDate.setTime(t.getDate());
        updateDateButton();
    }

    private void selectCategoryIfExists(String category) {
        if (category == null) return;
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinnerCategory.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (category.equals(adapter.getItem(i))) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void selectWallet(String walletId) {
        if (walletId == null) return;
        for (int i = 0; i < wallets.size(); i++) {
            if (walletId.equals(wallets.get(i).getId())) {
                spinnerWallet.setSelection(i);
                break;
            }
        }
    }

    private void updateCategorySpinner() {
        boolean isIncome = toggleGroupType.getCheckedButtonId() == R.id.radioIncome;
        String[] categories = isIncome ? AppConstants.INCOME_CATEGORIES : AppConstants.EXPENSE_CATEGORIES;
        List<String> categoryList = new ArrayList<>();
        for (String c : categories) {
            categoryList.add(c);
        }
        spinnerCategory.setAdapter(new CategoryDropdownAdapter(this, categoryList));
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

                if (isEditMode && originalTransaction != null) {
                    selectCategoryIfExists(originalTransaction.getCategory());
                    selectWallet(originalTransaction.getWalletId());
                }
            }
        }.execute();
    }

    private Transaction buildTransactionFromForm() {
        boolean isIncome = toggleGroupType.getCheckedButtonId() == R.id.radioIncome;
        String type = isIncome ? AppConstants.TYPE_INCOME : AppConstants.TYPE_EXPENSE;
        String category = spinnerCategory.getSelectedItem().toString();
        String note = editTextNote.getText().toString().trim();
        Wallet wallet = wallets.get(spinnerWallet.getSelectedItemPosition());
        double amount = Double.parseDouble(editTextAmount.getText().toString().trim());

        String id = isEditMode ? originalTransaction.getId() : null;
        return new Transaction(id, amount, type, category, note, selectedDate.getTime(), wallet.getId());
    }

    private void saveTransaction() {
        String amountStr = editTextAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số tiền!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số tiền không hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (wallets.isEmpty()) {
            Toast.makeText(this, "Chưa có ví nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction transaction = buildTransactionFromForm();
        buttonSave.setEnabled(false);

        new AsyncTask<Transaction, Void, Boolean>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground(Transaction... params) {
                final boolean[] success = {false};
                final Object lock = new Object();

                FirestoreHelper.OnDataListener<Void> listener = new FirestoreHelper.OnDataListener<Void>() {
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
                };

                if (isEditMode) {
                    firestoreHelper.updateTransaction(originalTransaction, params[0], listener);
                } else {
                    firestoreHelper.addTransaction(params[0], listener);
                }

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
                    String msg = isEditMode ? "Đã cập nhật giao dịch!" : "Đã lưu giao dịch!";
                    Toast.makeText(AddTransactionActivity.this, msg, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddTransactionActivity.this,
                            "Lỗi: " + (errorMsg != null ? errorMsg : "Không lưu được"), Toast.LENGTH_SHORT).show();
                }
            }
        }.execute(transaction);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa giao dịch")
                .setMessage("Bạn có chắc muốn xóa giao dịch này? Số dư ví sẽ được hoàn lại.")
                .setPositiveButton("Xóa", (d, w) -> deleteTransaction())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteTransaction() {
        buttonDelete.setEnabled(false);
        new AsyncTask<Void, Void, Boolean>() {
            private String errorMsg;

            @Override
            protected Boolean doInBackground(Void... voids) {
                final boolean[] success = {false};
                final Object lock = new Object();
                firestoreHelper.deleteTransaction(originalTransaction, new FirestoreHelper.OnDataListener<Void>() {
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
                buttonDelete.setEnabled(true);
                if (Boolean.TRUE.equals(ok)) {
                    Toast.makeText(AddTransactionActivity.this, "Đã xóa giao dịch!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddTransactionActivity.this,
                            "Lỗi: " + (errorMsg != null ? errorMsg : "Không xóa được"), Toast.LENGTH_SHORT).show();
                }
            }
        }.execute();
    }
}
