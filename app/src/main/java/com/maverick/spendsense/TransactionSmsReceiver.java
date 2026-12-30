package com.maverick.spendsense;

import android.content.*;
import android.provider.Telephony;

public class TransactionSmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction())) return;
        for (android.telephony.SmsMessage sms : Telephony.Sms.Intents.getMessagesFromIntent(intent)) {
            Transaction t=SmsParser.parse(sms.getMessageBody(),sms.getTimestampMillis());
            if(t!=null) new FinanceDb(context).add(t);
        }
    }
}
