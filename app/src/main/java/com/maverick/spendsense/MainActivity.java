package com.maverick.spendsense;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.Gravity;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    FinanceDb db;
    TextView summary, list;
    public void onCreate(Bundle b) {
        super.onCreate(b); db=new FinanceDb(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(28,28,28,28);
        TextView title=new TextView(this); title.setText("SpendSense"); title.setTextSize(28); title.setGravity(Gravity.CENTER);
        summary=new TextView(this); summary.setTextSize(18);
        Button importBtn=new Button(this); importBtn.setText("Import recent SMS");
        Button refresh=new Button(this); refresh.setText("Refresh dashboard");
        list=new TextView(this); list.setTextSize(14);
        root.addView(title); root.addView(summary); root.addView(importBtn); root.addView(refresh); root.addView(list);
        setContentView(root);
        importBtn.setOnClickListener(v -> importSms());
        refresh.setOnClickListener(v -> render());
        if(checkSelfPermission(Manifest.permission.READ_SMS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.READ_SMS,Manifest.permission.RECEIVE_SMS},41);
        render();
    }
    public void onRequestPermissionsResult(int r,String[] p,int[] g) {
        super.onRequestPermissionsResult(r,p,g); render();
    }
    void importSms() {
        if(checkSelfPermission(Manifest.permission.READ_SMS)!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_SMS,Manifest.permission.RECEIVE_SMS},41); return;
        }
        Cursor c=getContentResolver().query(Telephony.Sms.Inbox.CONTENT_URI,null,null,null,"date DESC LIMIT 500");
        int count=0;
        if(c!=null) try {
            int body=c.getColumnIndex(Telephony.Sms.BODY), date=c.getColumnIndex(Telephony.Sms.DATE);
            while(c.moveToNext()) { Transaction t=SmsParser.parse(c.getString(body),c.getLong(date)); if(t!=null && db.add(t)) count++; }
        } finally { c.close(); }
        Toast.makeText(this,"Imported "+count+" new transactions",Toast.LENGTH_LONG).show(); render();
    }
    void render() {
        double debit=0,credit=0; String month=new SimpleDateFormat("yyyy-MM",Locale.getDefault()).format(new Date());
        StringBuilder sb=new StringBuilder("Recent transactions\n\n");
        for(Transaction t:db.recent()) {
            if(t.date!=null && t.date.startsWith(month)) { if("DEBIT".equals(t.direction)) debit+=t.amount; else credit+=t.amount; }
            sb.append(t.date).append("  ").append(t.direction).append("  ₹").append(t.amount)
              .append("\n").append(t.merchant).append(" · ").append(t.category).append("\n\n");
        }
        summary.setText(String.format(Locale.getDefault(),"This month\nSpent: ₹%.2f    Received: ₹%.2f",debit,credit));
        list.setText(sb.length()>5000?sb.substring(0,5000):sb.toString());
    }
}
