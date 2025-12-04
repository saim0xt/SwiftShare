# Building SwiftShare APK (Without Android Studio)

## Method 1: Command Line Build ⚡ (Fastest)

### Requirements:
- JDK 17 installed

### Steps:

1. **Install JDK 17** (if not installed):
```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```

2. **Build APK**:
```powershell
# Navigate to project
cd "c:/Users/Sayaem A/sShare/SwiftShare"

# Run build script (easy way)
.\build.bat

# Or use Gradle directly
.\gradlew assembleDebug
```

3. **Find your APK**:
- Location: `app/build/outputs/apk/debug/app-debug.apk`
- Install on phone via USB or share the APK file

---

## Method 2: GitHub Actions ☁️ (Cloud Build)

Build APK in the cloud without using your PC resources!

### Setup:

1. **Create GitHub repository**:
```powershell
cd "c:/Users/Sayaem A/sShare/SwiftShare"
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/SwiftShare.git
git push -u origin main
```

2. **GitHub Actions will automatically build**:
   - Go to your repo → "Actions" tab
   - Download the APK from "Artifacts"

---

## Method 3: Online IDE 🌐

Use **GitHub Codespaces** or **Gitpod**:

1. Push code to GitHub
2. Open in Codespaces (free tier available)
3. Run: `./gradlew assembleDebug`
4. Download APK

---

## Method 4: VS Code with Gradle ⚡

Lightweight alternative to Android Studio:

1. **Install VS Code** (much lighter than Android Studio)
2. **Install extensions**:
   - Gradle for Java
   - Kotlin Language
3. **Open terminal in VS Code**:
   ```powershell
   ./gradlew assembleDebug
   ```

---

## Quick Build Script

I've created `build.bat` in your project. Just double-click it to build!

---

## Troubleshooting

### "gradlew not found"
- Make sure you're in the SwiftShare directory
- Run: `git clone` or ensure all files are present

### "JDK not found"
- Install JDK 17: https://adoptium.net/
- Or use: `winget install EclipseAdoptium.Temurin.17.JDK`

### "Build failed"
- Check Java version: `java -version` (should be 17)
- Clear cache: `./gradlew clean`
- Retry: `./gradlew assembleDebug`

---

## Recommended: Command Line + GitHub Actions

**Best workflow**:
1. Use command line for quick local builds
2. Use GitHub Actions for releases
3. No need for Android Studio at all!
