package com.example.quanlychitieu.models;

import java.io.Serializable;
import java.util.Date;

public class Transaction implements Serializable {
    private String id;
    private double amount;
    private String type;
    private String category;
    private String note;
    private Date date;
    private String walletId;

    public Transaction() {}

    public Transaction(String id, double amount, String type, String category, String note, Date date, String walletId) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.note = note;
        this.date = date;
        this.walletId = walletId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }
}
