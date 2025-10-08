# Hanuman Chalisa App

An Android application providing the Hanuman Chalisa, Hanuman Aarti, Bajrang Baan, Hanuman Ashtak, Sundar Kand and related features. Built in Java and XML using Android Studio.

## 📱 Overview

The Hanuman Chalisa App is designed to offer a comprehensive devotional experience, making it easy to read, listen, and interact with various Hanuman prayers and texts. The app features a clean UI and also manages user profiles and authentication for a personalized experience.

## ✨ Main Features

- **Hanuman Chalisa**: Read and interact with the complete Hanuman Chalisa text.
- **Hanuman Aarti**: Access Hanuman Aarti within the app.
- **Bajrang Baan**: Dedicated section for Bajrang Baan recitation.
- **Hanuman Ashtak and Sundar Kand**: Separate screens and texts provided.
- **Devotional Mantras**: Includes key Hanuman mantras and paths.
- **User Authentication**: Simple login for personalized profiles.
- **Profile Management**: Create and manage profiles for each user.
- **Splash Screen**: Friendly loading experience.

## 🏗️ Project Structure

```
Hanuman-Chalisa-App/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/safesidedevelopers/shreehanumanchalisa/
│   │   │   │   ├── Bajrang_ban.java
│   │   │   │   ├── Hanuman_Aarti.java
│   │   │   │   ├── Hanuman_Chalisa.java
│   │   │   │   ├── LoginActivity.java
│   │   │   │   ├── MainActivity.java
│   │   │   │   ├── Mantra.java
│   │   │   │   ├── Sankat_mochan_path.java
│   │   │   │   ├── SplashActivity.java
│   │   │   │   ├── Sundar_kannd.java
│   │   │   │   └── UserProfileActivity.java
│   │   │   ├── assets/
│   │   │   │   ├── hanumanchalisa.txt
│   │   │   │   ├── hanuman_aarti.txt
│   │   │   │   ├── bajrangbaan.txt
│   │   │   │   ├── Hanuman_ashtak.txt
│   │   │   │   ├── sundar_kand.txt
│   │   │   │   └── mantra.txt
│   │   │   ├── res/ (layouts, drawables, values)
│   │   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── nativetemplates/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/google/android/ads/nativetemplates/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
├── build.gradle
├── gradle.properties
├── gradle/
├── gradlew, gradlew.bat
├── settings.gradle
└── .gitignore
```

## 📥 Installation & Build

### Steps

1. **Clone the Repo:**
   ```
   git clone https://github.com/harshalnagare123/Hanuman-Chalisa-App.git
   cd Hanuman-Chalisa-App
   ```
2. **Open in Android Studio:**  
   - Select "Open an Existing Project"  
   - Choose the cloned folder  
   - Wait for Gradle sync
3. **Build the Project:**
   - `./gradlew build`  
   - Or use "Build > Make Project" in Android Studio
4. **Run on Device/Emulator:**
   - Connect Android device (USB debugging enabled)  
   - Or start an emulator  
   - Click "Run" in Android Studio  
   - Or use `./gradlew installDebug`

## 🐛 Known Issues & Future Improvements

- Night mode/theme toggle
- Widget support for quick access
- Enhancements to user experience
- Localization for multiple languages

## 📞 Support

For issues, questions, or suggestions:
- Open an issue in the GitHub repository
- Check existing issues for solutions
- Contribute to discussions

  **Note**: Fill out all required credentials before running the application.
