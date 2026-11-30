#!/usr/bin/env sh
# Compila e executa. Uso: ./executar.sh [--experimentos]
cd "$(dirname "$0")" || exit 1
rm -rf bin && mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java") || exit 1
java -cp bin br.com.unicuritiba.escalonador.App "$@"
