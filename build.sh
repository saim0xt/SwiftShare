#!/bin/bash
# Gradle wrapper script for Unix/Linux/Mac

cd "$(dirname "$0")"
./gradlew assembleDebug

echo ""
echo "✅ Build complete!"
echo "📦 APK location: app/build/outputs/apk/debug/app-debug.apk"
