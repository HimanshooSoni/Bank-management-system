#!/bin/bash
# ============================================================
#  BankManagementSystem - Build & Run Script
# ============================================================
#  Requirements: Java 17+ (uses pattern matching, text blocks)
#  Run: chmod +x build.sh && ./build.sh
# ============================================================

echo "🏦 JavaCore National Bank - Build Script"
echo "========================================="

# Create output directory
mkdir -p out reports

# Compile all Java files
echo "📦 Compiling..."
find src -name "*.java" | xargs javac -d out

if [ $? -eq 0 ]; then
    echo "✅ Build successful!"
    echo ""
    echo "🚀 Running demo..."
    echo "========================================="
    cd out
    java com.bank.main.BankDemo
else
    echo "❌ Build failed. Check errors above."
    exit 1
fi
