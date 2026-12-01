#!/usr/bin/env bash
# Script de Verificacao Final e Empacotamento (QUA-06) - Linux / Unix
# Autor: Davi Santos - Matricula: 202565136AC

set -euo pipefail
cd "$(dirname "$0")"

echo "=== [1/5] Verificando cabecalhos obrigatorios nos arquivos .java ==="
faltando=0
while IFS= read -r -d '' arquivo; do
    if ! head -n 5 "$arquivo" | grep -qiE "Autor|Matr"; then
        echo "ERRO: Sem cabecalho em $arquivo"
        faltando=1
    fi
done < <(find src -name "*.java" -print0)

if [ "$faltando" -ne 0 ]; then
    exit 1
fi
echo "OK: Todos os arquivos .java possuem cabecalho de autoria."

echo "=== [2/5] Verificando ausencia de setLayout(null) na camada Swing ==="
if grep -rnE "setLayout[[:space:]]*\([[:space:]]*null[[:space:]]*\)" src/main/java/com/rufood/ui/; then
    echo "ERRO: Uso proibido de setLayout(null) detectado."
    exit 1
fi
echo "OK: Nenhum posicionamento absoluto encontrado."

echo "=== [3/5] Executando clean compile e suite JUnit via Maven ==="
if command -v mvn >/dev/null 2>&1; then
    mvn clean test
else
    chmod +x mvnw
    ./mvnw clean test
fi

echo "=== [4/5] Validando execucao principal e geracao da pasta data/ ==="
java -cp target/classes com.rufood.Main --cli
for arq in data/usuarios.txt data/cardapios.txt data/cupons.txt data/pedidos.txt docs/relatorio_tecnico.pdf docs/diagrama_classes.md docs/diagrama_classes.puml; do
    if [ ! -f "$arq" ]; then
        echo "ERRO: Arquivo ausente na base pre-preenchida: $arq"
        exit 1
    fi
done
echo "OK: Base de dados pre-preenchida validada em data/."

echo "=== [5/5] Gerando pacote ZIP de entrega ==="
ZIP_DEST="../RUFood_DaviSantos_202565136AC.zip"
rm -f "$ZIP_DEST"
zip -r "$ZIP_DEST" src data docs .mvn pom.xml mvnw mvnw.cmd README.md verificar_entrega.ps1 verificar_entrega.sh
echo "SUCESSO: Pacote de entrega gerado em $ZIP_DEST"
