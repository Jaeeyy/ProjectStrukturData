#!/bin/bash
# Compile semua file Java ke folder bin/
set -e
echo "Compiling..."
rm -rf bin
mkdir -p bin
javac -d bin $(find src -name "*.java")
echo "Selesai. Jalankan dengan ./run.sh"
