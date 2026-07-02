package com.example.quanlychitieu.firebase;

import com.example.quanlychitieu.models.Transaction;
import com.example.quanlychitieu.models.Wallet;
import com.example.quanlychitieu.utils.AppConstants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreHelper {
    private final FirebaseFirestore db;
    private final String userId;

    public FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    private DocumentReference userDoc() {
        return db.collection("users").document(userId);
    }

    public void getWallets(OnDataListener<List<Wallet>> listener) {
        userDoc().collection("wallets")
                .orderBy("name", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Wallet> list = new ArrayList<>();
                    snap.forEach(doc -> list.add(mapToWallet(doc.getId(), doc.getData())));
                    listener.onSuccess(list);
                })
                .addOnFailureListener(listener::onFailure);
    }

    public void addWallet(Wallet wallet, OnDataListener<Void> listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", wallet.getName());
        data.put("balance", wallet.getBalance());
        data.put("type", wallet.getType());

        userDoc().collection("wallets")
                .add(data)
                .addOnSuccessListener(ref -> listener.onSuccess(null))
                .addOnFailureListener(listener::onFailure);
    }

    public void getTransactions(OnDataListener<List<Transaction>> listener) {
        userDoc().collection("transactions")
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Transaction> list = new ArrayList<>();
                    snap.forEach(doc -> list.add(mapToTransaction(doc.getId(), doc.getData())));
                    listener.onSuccess(list);
                })
                .addOnFailureListener(listener::onFailure);
    }

    public void addTransaction(Transaction transaction, OnDataListener<Void> listener) {
        userDoc().collection("transactions")
                .add(transactionToMap(transaction))
                .addOnSuccessListener(ref -> applyTransactionEffect(transaction, false, listener))
                .addOnFailureListener(listener::onFailure);
    }

    public void updateTransaction(Transaction oldTxn, Transaction newTxn, OnDataListener<Void> listener) {
        applyTransactionEffect(oldTxn, true, new FirestoreHelper.OnDataListener<Void>() {
            @Override
            public void onSuccess(Void data) {
                applyTransactionEffect(newTxn, false, new FirestoreHelper.OnDataListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        userDoc().collection("transactions").document(newTxn.getId())
                                .update(transactionToMap(newTxn))
                                .addOnSuccessListener(unused -> listener.onSuccess(null))
                                .addOnFailureListener(listener::onFailure);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        listener.onFailure(e);
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                listener.onFailure(e);
            }
        });
    }

    public void deleteTransaction(Transaction transaction, OnDataListener<Void> listener) {
        applyTransactionEffect(transaction, true, new FirestoreHelper.OnDataListener<Void>() {
            @Override
            public void onSuccess(Void data) {
                userDoc().collection("transactions").document(transaction.getId())
                        .delete()
                        .addOnSuccessListener(unused -> listener.onSuccess(null))
                        .addOnFailureListener(listener::onFailure);
            }

            @Override
            public void onFailure(Exception e) {
                listener.onFailure(e);
            }
        });
    }

    private void applyTransactionEffect(Transaction transaction, boolean reverse, OnDataListener<Void> listener) {
        double delta = getBalanceDelta(transaction);
        if (reverse) {
            delta = -delta;
        }
        adjustWalletBalance(transaction.getWalletId(), delta, listener);
    }

    private double getBalanceDelta(Transaction transaction) {
        if (AppConstants.TYPE_INCOME.equals(transaction.getType())) {
            return transaction.getAmount();
        }
        return -transaction.getAmount();
    }

    private void adjustWalletBalance(String walletId, double delta, OnDataListener<Void> listener) {
        userDoc().collection("wallets").document(walletId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        listener.onFailure(new Exception("Không tìm thấy ví"));
                        return;
                    }
                    double balance = doc.getDouble("balance") != null ? doc.getDouble("balance") : 0;
                    balance += delta;
                    doc.getReference().update("balance", balance)
                            .addOnSuccessListener(unused -> listener.onSuccess(null))
                            .addOnFailureListener(listener::onFailure);
                })
                .addOnFailureListener(listener::onFailure);
    }

    private Map<String, Object> transactionToMap(Transaction t) {
        Map<String, Object> data = new HashMap<>();
        data.put("amount", t.getAmount());
        data.put("type", t.getType());
        data.put("category", t.getCategory());
        data.put("note", t.getNote() != null ? t.getNote() : "");
        data.put("date", t.getDate().getTime());
        data.put("walletId", t.getWalletId());
        return data;
    }

    private Wallet mapToWallet(String id, Map<String, Object> data) {
        String name = data.get("name") != null ? (String) data.get("name") : "";
        double balance = data.get("balance") != null ? ((Number) data.get("balance")).doubleValue() : 0;
        String type = data.get("type") != null ? (String) data.get("type") : AppConstants.WALLET_CASH;
        return new Wallet(id, name, balance, type);
    }

    private Transaction mapToTransaction(String id, Map<String, Object> data) {
        double amount = data.get("amount") != null ? ((Number) data.get("amount")).doubleValue() : 0;
        String type = (String) data.get("type");
        String category = (String) data.get("category");
        String note = data.get("note") != null ? (String) data.get("note") : "";
        long dateMs = data.get("date") != null ? ((Number) data.get("date")).longValue() : System.currentTimeMillis();
        String walletId = (String) data.get("walletId");
        return new Transaction(id, amount, type, category, note, new Date(dateMs), walletId);
    }

    public interface OnDataListener<T> {
        void onSuccess(T data);
        void onFailure(Exception e);
    }
}
