# BudgetKu

A personal finance tracker designed for college students and young professionals.

## Features
* **Multi-Currency Support:** Track income and expenses in USD, EUR, GBP, QAR, AED, SAR, KWD, IDR, and MYR.
* **Offline-First Room Database:** All transactions, goals, and categories are saved locally for offline support.
* **Visual Reports:** Analyze your spending with beautiful custom-drawn Material 3 charts.
* **Modern UI:** Built fully in Jetpack Compose, adopting a custom Deep Forest Green and Warm Yellow palette.
* **Firebase Authentication:** Built-in email/password authentication flow with auto-login capabilities.

## Setup & Run Instructions

### 1. Firebase Integration (MANDATORY FOR AUTH)
To enable cloud sync and real authentication:
1. Create a Firebase Project in the Firebase Console.
2. Add an Android app with the package name `com.aistudio.budgetku.kznmb`.
3. Enable **Authentication** (Email/Password) in the Firebase Console.
4. Download the `google-services.json` file.
5. **Upload the `google-services.json` file** directly into the `app/` directory of this workspace using the file explorer.
6. Rebuild and launch.

## Financial Accuracy
All monetary calculations in the `DashboardScreen` and `ExchangeRateRepository` use `BigDecimal` to ensure absolute precision, avoiding the floating-point inaccuracies typical of `Double` or `Float`.
