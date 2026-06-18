# Calculator App 📱

A feature-rich Android calculator built with **Kotlin** and **Material Design**. Supports basic arithmetic, scientific operations, memory functions, and a calculation history.

## 🧮 Features
- **Basic Operations** – Addition, subtraction, multiplication, division.
- **Scientific Functions** – Square, square root, reciprocal (1/x), percentage, sign toggle.
- **Memory** – M+, M-, MR (recall), long-press MR to clear memory.
- **History** – Saves the last 50 calculations. View and clear history.
- **Responsive UI** – Clean layout with digit grouping and expression preview.
- **Error Handling** – Shows "Error" on division by zero or invalid inputs.
- **State Preservation** – Retains current input, operator, and memory on screen rotation.
- **No Scientific Notation** – Results are displayed in plain decimal format.

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest version recommended)
- Android SDK (minSdk 27, targetSdk 36)
- JDK 11 or higher

### Clone & Build
```bash
git clone https://github.com/pandyaomsanjay/calculator.git
cd calculator
```

Open the project in Android Studio, sync Gradle, and run on an emulator or physical device.

### Dependencies
Add these to your `app/build.gradle`:
```groovy
dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

## 🎮 How to Use
- Tap number and operation buttons to build expressions.
- Press **=** to compute the result.
- Use **C** to clear everything, **CE** to clear current entry, **⌫** to delete last digit.
- Use **M+** / **M-** to add/subtract the current value from memory.
- Press **MR** to insert the stored memory value.
- Tap **📜** (history) to view past calculations.
- Long-press **MR** to clear memory.

## 🧪 Testing
Run unit tests:
```bash
./gradlew test
```
Instrumentation tests (Espresso) are included for UI interactions.

## 📁 Project Structure
```
app/src/main/java/com/example/calculator/
├── CalculatorActivity.kt       # Main calculator logic
├── HistoryActivity.kt          # History list screen
├── HistoryAdapter.kt           # RecyclerView adapter for history
├── HistoryItem.kt              # Data class for each history entry
├── HistoryManager.kt           # SharedPreferences storage for history
├── MainActivity.kt             # Splash screen (2s delay)
└── WelcomeActivity.kt          # Welcome screen with "Open Calculator" button
```

## 🔧 Key Fixes Implemented
- Division by zero now shows **"Error"** instead of returning `0.0`.
- State is restored on rotation (saved in `Bundle`).
- Memory indicator (M) is cleared when pressing **C**.
- Results are displayed in normal decimal notation (no scientific exponent).

## 📄 License
This project is open source and available under the MIT License.

---

**Built with ❤️ using Kotlin and Material Design.**
