<div align="center">

# BMI & BMR Calculator

### A premium-feel Android health tracker — Java · Material 3 · Firebase

Calculate **Body Mass Index (BMI)** and **Basal Metabolic Rate (BMR)**, see your
ideal-weight goal, visualise your diet plan, and track your history with
real-time Firebase sync — in light and dark themes.

![Android](https://img.shields.io/badge/Android-API%2024%2B-0B6E4F)
![Java](https://img.shields.io/badge/Java-Android%20Studio-074C36)
![Material 3](https://img.shields.io/badge/UI-Material%203-14A37A)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFA000)
![Unit tested](https://img.shields.io/badge/Logic-Unit%20tested-2E7D32)

</div>

<img src="docs/images/ai-generated-bmi-bmr-illustration.svg" alt="AI-generated illustration of BMI and BMR Calculator" width="100%"><p><em>AI-generated illustration — not a real screenshot.</em></p><h2>Download</h2><p><a href="https://github.com/hasan2733/BMI_and_BMR_calculator_Project/releases/download/v1.0.0/BMI-BMR-Calculator.apk"><strong>Download BMI-BMR-Calculator.apk (v1.0.0)</strong></a></p><p>Verified release asset from the successful Build APK workflow. Install on Android 7.0 (API 24) or newer.</p><h3>Build the APK from source</h3>

Build a debug APK from source (Android Studio JDK 17):

```bash
./gradlew testDebugUnitTest assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

The verified v1.0.0 release APK above is ready to install on Android 7.0 (API 24) or newer.
Use the verified download link above.
Verified download: https://github.com/hasan2733/BMI_and_BMR_calculator_Project/releases/download/v1.0.0/BMI-BMR-Calculator.apk

---

## ✨ Highlights

- BMI & BMR calculation with unit tests  
- Ideal weight goal suggestion  
- Smart age-based input validation  
- Firebase Authentication & Database  
- Admin & User role system  
- Custom diet pie chart visualization  

---

## 🧠 About the Project

The **BMI & BMR Health Tracker** helps users understand common BMI/BMR estimates and track them over time.

Instead of only showing numbers, the app:
- Explains health status clearly
- Suggests ideal weight goals
- Visualizes diet distribution
- Stores history in Firebase for future tracking

Calculation logic is kept in a pure, unit-tested `HealthCalculator` class, separate from the Android UI.

---

## 🚀 Core Features

### 🔹 Health Calculations
- BMI calculation with category (Underweight, Healthy Weight, Overweight, Obese)
- BMR calculation using the **Harris-Benedict equations** (the equations implemented in `HealthCalculator.java`)
- Ideal weight range based on height

### 🔹 Smart Validation System
- Age limit: **5–120 years**
- Height & weight realism check
- Age group logic:
  - Child
  - Teenager
  - Adult
  - Senior

### 🔹 User Experience
- Metric & Imperial unit support
- Material UI with light/dark themes and accessible touch targets  
- Dynamic diet chart using Canvas
- History tracking with delete option

---

## 👤 User Module

- Register & Login using Firebase Auth
- Calculate BMI, BMR & weight goals
- Save calculation history
- View personalized diet plan
- Real-time data sync with Firebase

---

## 🛡️ Admin Module

- Admin access
- ⚠️ The in-app admin key is a **demo-only client-side check**, not real security: anyone with the app can read it, so treat it as public. For production, use Firebase custom claims plus Realtime Database rules, and rotate any key that was ever published.
- View all registered users
- Monitor health trends and records

---

## 🛠️ Tech Stack

| Category | Technology |
|--------|------------|
| Language | Java |
| IDE | Android Studio |
| UI | XML, Material Design |
| Charts | Canvas (Custom Pie Chart) |
| Backend | Firebase Realtime Database |
| Auth | Firebase Authentication |
| Architecture | Activity-based UI + pure calculation logic |

---

## 🏗️ Architecture Overview

The project uses an activity-based Android UI with calculation logic kept
separate so it can be unit-tested:

- **Model**
  - `User.java`
  - `BmiRecord.java`
- **View**
  - XML Layouts
  - `PieChartView.java`
- **Activities / logic**
  - `LoginActivity`, `RegisterActivity`, `MainActivity`, `DietChartActivity`, admin activities
  - `HealthCalculator.java` (pure BMI/BMR logic, unit-tested)

---

## 🚀 Getting Started

### 🔧 Clone the Repository

```bash
git clone https://github.com/hasan2733/BMI_and_BMR_calculator_Project.git
cd BMI_and_BMR_calculator_Project
```

Requirements: Android Studio with JDK 17 (bundled with recent Android
Studio versions) and an emulator or device running Android 7.0 (API 24) or
newer. Open the project in Android Studio, let Gradle sync, then run the
`app` configuration. To run the host-side unit tests and build a debug APK
from a terminal:

```bash
./gradlew testDebugUnitTest assembleDebug
```

## 🔥 Firebase Setup, Usage & Screenshots

### 🔧 Firebase Setup
- Create a Firebase project
- Add Android app with package name: `bd.edu.seu`
- Place **your own** `google-services.json` inside the `app/` folder (the committed file points at the original author's Firebase project; replace it with yours before using your own backend)
- Enable **Email/Password Authentication**
- Enable **Firebase Realtime Database**

---

### 📖 How to Use the App
- Select unit system (Metric / Imperial)
- Enter **Age, Weight, and Height**
- App validates inputs automatically
- Tap **Calculate**
- View **BMI, BMR & Ideal Weight Goal**
- Open **Diet Plan** to see the nutrition breakdown. Estimated daily needs are shown as **BMR × 1.2** (a light-activity estimate, not a personal prescription)

---

### 🖼️ UI Previews (current design)

> These are previews rendered from the app layouts to show the current
> design — not device screenshots. Sample values are illustrative.

| Login | Dashboard | Diet Plan |
|---|---|---|
| <img width="240" alt="Login UI preview" src="docs/images/ui-preview-login.svg" /> | <img width="240" alt="Dashboard UI preview" src="docs/images/ui-preview-dashboard.svg" /> | <img width="240" alt="Diet plan UI preview" src="docs/images/ui-preview-diet-plan.svg" /> |

### 📸 Original Screenshots
**Login Screen** 

<img width="373" height="811" alt="Screenshot 2025-12-22 205319" src="https://github.com/user-attachments/assets/0be3a4e4-f25e-45a1-bcea-0585779bf49a" />

**Dashboard**

<img width="361" height="806" alt="Screenshot 2025-12-22 205154" src="https://github.com/user-attachments/assets/0ce62d6a-cf39-4520-aeeb-74e92098a2f8" />

**Diet Chart**

<img width="365" height="811" alt="Screenshot 2025-12-22 205214" src="https://github.com/user-attachments/assets/7ee2fca6-6119-417c-8fb4-50290175dd55" />

**History**

<img width="357" height="807" alt="Screenshot 2025-12-22 205235" src="https://github.com/user-attachments/assets/1cd65723-37df-432b-9159-64c8e983c235" />

**Health Tips**

<img width="350" height="773" alt="Screenshot 2025-12-22 205302" src="https://github.com/user-attachments/assets/4bd1d6ca-40ae-40af-8109-7add8b97aef9" />


---

## 🧮 Formulas Used

- **BMI** = weight (kg) / height (m)². Categories in the app:
  Underweight (< 18.5), Healthy Weight (18.5–< 24.9),
  Overweight (24.9–< 30), Obese (≥ 30).
- **BMR (Harris-Benedict)**, weight in kg, height in cm, age in years:
  - Male: `66.47 + 13.75 × weight + 5.003 × height − 6.755 × age`
  - Female: `655.1 + 9.563 × weight + 1.85 × height − 4.676 × age`
- **Ideal weight range** = 18.5 × height (m)² to 24.9 × height (m)², in kg.
- Imperial inputs are converted first (lb → kg, ft/in → m).

> ⚠️ BMI and BMR are general estimates, not medical advice. They do not
> account for muscle mass, pregnancy, or individual health conditions.
> Consult a qualified health professional for personal guidance.

---

## 👨‍💻 Author

**Abid Hasan**  
🎓 CSE Student, Southeast University  
💡 Interests: Android Development, Java & Full-Stack Engineering
