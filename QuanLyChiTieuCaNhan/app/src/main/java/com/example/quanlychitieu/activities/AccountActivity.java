package com.example.quanlychitieu.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlychitieu.R;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AccountActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private TextView textViewEmail;
    private EditText editTextCurrentPassword, editTextNewPassword, editTextConfirmPassword;
    private EditText editTextNewEmail, editTextEmailPassword;
    private EditText editTextDeletePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        textViewEmail = findViewById(R.id.textViewEmail);
        editTextCurrentPassword = findViewById(R.id.editTextCurrentPassword);
        editTextNewPassword = findViewById(R.id.editTextNewPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        editTextNewEmail = findViewById(R.id.editTextNewEmail);
        editTextEmailPassword = findViewById(R.id.editTextEmailPassword);
        editTextDeletePassword = findViewById(R.id.editTextDeletePassword);

        Button buttonChangePassword = findViewById(R.id.buttonChangePassword);
        Button buttonChangeEmail = findViewById(R.id.buttonChangeEmail);
        Button buttonDeleteAccount = findViewById(R.id.buttonDeleteAccount);
        Button buttonLogout = findViewById(R.id.buttonLogout);

        String email = currentUser.getEmail();
        textViewEmail.setText(email != null ? email : "—");

        buttonChangePassword.setOnClickListener(v -> changePassword());
        buttonChangeEmail.setOnClickListener(v -> changeEmail());
        buttonDeleteAccount.setOnClickListener(v -> confirmDeleteAccount());
        buttonLogout.setOnClickListener(v -> logout());
    }

    private void changePassword() {
        String currentPass = editTextCurrentPassword.getText().toString().trim();
        String newPass = editTextNewPassword.getText().toString().trim();
        String confirmPass = editTextConfirmPassword.getText().toString().trim();

        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPass.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới tối thiểu 6 ký tự!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!newPass.equals(confirmPass)) {
            Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = currentUser.getEmail();
        if (email == null) {
            Toast.makeText(this, "Không thể đổi mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(email, currentPass);
        currentUser.reauthenticate(credential)
                .addOnSuccessListener(unused -> currentUser.updatePassword(newPass)
                        .addOnSuccessListener(u -> {
                            Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                            editTextCurrentPassword.setText("");
                            editTextNewPassword.setText("");
                            editTextConfirmPassword.setText("");
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Mật khẩu hiện tại không đúng!", Toast.LENGTH_SHORT).show());
    }

    private void changeEmail() {
        String newEmail = editTextNewEmail.getText().toString().trim();
        String password = editTextEmailPassword.getText().toString().trim();

        if (newEmail.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email mới và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentEmail = currentUser.getEmail();
        if (currentEmail == null) {
            Toast.makeText(this, "Không thể đổi email!", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(currentEmail, password);
        currentUser.reauthenticate(credential)
                .addOnSuccessListener(unused -> currentUser.updateEmail(newEmail)
                        .addOnSuccessListener(u -> {
                            Toast.makeText(this, "Đổi email thành công!", Toast.LENGTH_SHORT).show();
                            textViewEmail.setText(newEmail);
                            editTextNewEmail.setText("");
                            editTextEmailPassword.setText("");
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Mật khẩu không đúng!", Toast.LENGTH_SHORT).show());
    }

    private void confirmDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa tài khoản")
                .setMessage("Toàn bộ dữ liệu giao dịch và ví sẽ bị xóa vĩnh viễn. Bạn có chắc chắn?")
                .setPositiveButton("Xóa", (d, w) -> deleteAccount())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteAccount() {
        String password = editTextDeletePassword.getText().toString().trim();
        if (password.isEmpty()) {
            Toast.makeText(this, "Nhập mật khẩu để xác nhận xóa!", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = currentUser.getEmail();
        if (email == null) {
            Toast.makeText(this, "Không thể xóa tài khoản!", Toast.LENGTH_SHORT).show();
            return;
        }

        AuthCredential credential = EmailAuthProvider.getCredential(email, password);
        currentUser.reauthenticate(credential)
                .addOnSuccessListener(unused -> currentUser.delete()
                        .addOnSuccessListener(u -> {
                            Toast.makeText(this, "Đã xóa tài khoản!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, LoginActivity.class));
                            finishAffinity();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Mật khẩu không đúng!", Toast.LENGTH_SHORT).show());
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finishAffinity();
    }
}
