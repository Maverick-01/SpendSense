# SpendSense

Android SMS expense tracker prototype. Transactions are stored locally in SQLite. SMS parsing is heuristic; verify imported transactions before relying on totals.

## Build on GitHub
Open **Actions** and run **Build SpendSense APK** (or push a commit). On success, download the `SpendSense-debug-apk` artifact and install `app-debug.apk` on your Android phone.

## Features in this prototype
- Reads transaction SMS after explicit Android SMS permission
- Parses likely debit/credit amounts, merchant, account suffix and category
- Stores parsed transaction fields locally in SQLite
- Shows monthly income, spending, category totals and recent transactions

## Limitations
This is an early prototype. SMS formats vary by bank and UPI provider; parsing may miss or misclassify messages. It does not yet implement budgets, exports, recurring-payment detection, alerts, transaction editing or advanced charts. Review results manually. SMS permission is sensitive and this prototype is intended for personal sideload testing, not Play Store distribution.
