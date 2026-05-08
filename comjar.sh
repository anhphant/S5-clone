#!/bin/bash
set -e

SRC=src
OUT=../out

mkdir -p "$OUT"

echo "==> Finding Java sources..."
find "$SRC" -name "*.java" > sources.txt

echo "==> Compiling..."
javac -d "$OUT" @sources.txt

rm sources.txt

echo "==> Packaging JAR..."

package_jar() {
    local jar_name=$1
    local main_class=$2
    local manifest_file="manifest_${jar_name}.mf"

    printf "Manifest-Version: 1.0\nMain-Class: %s\n\n" "$main_class" > "$manifest_file"

    jar cfm "../${jar_name}.jar" "$manifest_file" -C "$OUT" .

    rm "$manifest_file"

    echo "  Built ${jar_name}.jar (Main-Class: ${main_class})"
}

package_jar "S5" "S5_CLI"

echo "==> Done."