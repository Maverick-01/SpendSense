package com.maverick.spendsense;

public class Transaction {
    public long id;
    public String date, merchant, account, category, direction, fingerprint;
    public double amount;
    public Transaction(long id, String date, String merchant, String account, String category,
                       String direction, double amount, String fingerprint) {
        this.id=id; this.date=date; this.merchant=merchant; this.account=account;
        this.category=category; this.direction=direction; this.amount=amount; this.fingerprint=fingerprint;
    }
}
