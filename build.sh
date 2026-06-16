#!/bin/bash
echo "=== Compilation CarRental ==="
mkdir -p out

# Find all .java files
find src -name "*.java" > sources.txt

# Compile
javac -d out -sourcepath src @sources.txt 2>&1

if [ $? -eq 0 ]; then
    echo "✓ Compilation réussie!"
    echo ""
    echo "=== Lancement de l'application ==="
    cd out
    java -Dawt.useSystemAAFontSettings=on -Dswing.aatext=true Main
else
    echo "✗ Erreurs de compilation"
fi
