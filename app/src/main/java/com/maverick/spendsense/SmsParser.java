package com.maverick.spendsense;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

public class SmsParser {
    public static Transaction parse(String body, long time) {
        if (body==null) return null;
        String s=body.replace(",", "");
        String lower=s.toLowerCase(Locale.ROOT);
        if (!(lower.contains("debited") || lower.contains("spent") || lower.contains("paid") ||
              lower.contains("credited") || lower.contains("received") || lower.contains("txn") ||
              lower.contains("transaction"))) return null;
        Matcher m=Pattern.compile("(?i)(?:rs\\.?|inr|₹)\\s*([0-9]+(?:\\.[0-9]{1,2})?)").matcher(s);
        if (!m.find()) return null;
        double amount;
        try { amount=Double.parseDouble(m.group(1)); } catch(Exception e) { return null; }
        String direction=(lower.contains("credited") || lower.contains("received")) ? "CREDIT" : "DEBIT";
        String merchant="Unknown merchant";
        Matcher pay=Pattern.compile("(?i)(?:to|at|from)\\s+([A-Za-z0-9 .&_-]{2,35})").matcher(s);
        if(pay.find()) merchant=pay.group(1).trim().replaceAll("[. ]+$","");
        String account=""; Matcher ac=Pattern.compile("(?i)(?:a/c|acct|account|card)[^0-9]{0,12}([0-9]{3,6})").matcher(s);
        if(ac.find()) account=ac.group(1);
        String cat="Other";
        if(lower.matches(".*(swiggy|zomato|restaurant|food|cafe).*")) cat="Food";
        else if(lower.matches(".*(uber|ola|fuel|petrol|metro).*")) cat="Transport";
        else if(lower.matches(".*(amazon|flipkart|shopping|purchase).*")) cat="Shopping";
        else if(lower.matches(".*(electricity|water bill|recharge|broadband).*")) cat="Bills";
        String date=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date(time));
        String fp;
        try { fp=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((s+time).getBytes("UTF-8"))); }
        catch(Exception e) { fp=s+time; }
        return new Transaction(0,date,merchant,account,cat,direction,amount,fp);
    }
}
