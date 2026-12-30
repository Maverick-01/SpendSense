package com.maverick.spendsense;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class FinanceDb extends SQLiteOpenHelper {
    public FinanceDb(Context c) { super(c, "spendsense.db", null, 1); }
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT, merchant TEXT, account TEXT, category TEXT, direction TEXT, amount REAL, fingerprint TEXT UNIQUE)");
    }
    public void onUpgrade(SQLiteDatabase db,int oldV,int newV) {}
    public synchronized boolean add(Transaction t) {
        ContentValues v=new ContentValues(); v.put("date",t.date); v.put("merchant",t.merchant);
        v.put("account",t.account); v.put("category",t.category); v.put("direction",t.direction);
        v.put("amount",t.amount); v.put("fingerprint",t.fingerprint);
        return getWritableDatabase().insertWithOnConflict("transactions",null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1;
    }
    public List<Transaction> recent() {
        List<Transaction> out=new ArrayList<>();
        Cursor c=getReadableDatabase().rawQuery("SELECT id,date,merchant,account,category,direction,amount,fingerprint FROM transactions ORDER BY id DESC LIMIT 100",null);
        try { while(c.moveToNext()) out.add(new Transaction(c.getLong(0),c.getString(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getDouble(6),c.getString(7))); } finally { c.close(); }
        return out;
    }
}
