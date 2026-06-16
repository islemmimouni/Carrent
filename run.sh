#!/bin/bash
# CarRental Pro - Script de lancement
echo "=== CarRental Pro ==="

# Vérifier que sqlite3 est installé
if ! command -v sqlite3 &> /dev/null; then
    echo "Installation de sqlite3..."
    sudo apt-get install -y sqlite3 2>/dev/null || brew install sqlite3 2>/dev/null
fi

# Lancer l'application
java -Dawt.useSystemAAFontSettings=on -Dswing.aatext=true -jar CarRental.jar
