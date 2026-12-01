# Script de Verificacao Final e Empacotamento (QUA-06) - Windows PowerShell
# Autor: Davi Santos - Matricula: 202565136AC

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "=== [1/5] Verificando cabecalhos obrigatorios nos arquivos .java ===" -ForegroundColor Cyan
$arquivosJava = Get-ChildItem -Recurse -Path "src" -Filter "*.java"
$semCabecalho = @()
foreach ($arq in $arquivosJava) {
    $topo = (Get-Content $arq.FullName -TotalCount 5) -join "`n"
    if ($topo -notmatch "Autor" -and $topo -notmatch "Matr") {
        $semCabecalho += $arq.FullName
    }
}
if ($semCabecalho.Count -gt 0) {
    Write-Error "Arquivos .java sem cabecalho de autor/matricula:`n$($semCabecalho -join "`n")"
}
Write-Host "OK: Todos os $($arquivosJava.Count) arquivos .java possuem cabecalho de autoria." -ForegroundColor Green

Write-Host "=== [2/5] Verificando ausencia de setLayout(null) na camada Swing ===" -ForegroundColor Cyan
$usoLayoutNulo = Select-String -Path "src\main\java\com\rufood\ui\*.java" -Pattern "setLayout\s*\(\s*null\s*\)"
if ($usoLayoutNulo) {
    Write-Error "Proibido usar setLayout(null): encontrado em $usoLayoutNulo"
}
Write-Host "OK: Nenhum posicionamento absoluto encontrado." -ForegroundColor Green

Write-Host "=== [3/5] Executando clean compile e suíte JUnit via Maven ===" -ForegroundColor Cyan
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    mvn clean test
} else {
    & java "-Dmaven.multiModuleProjectDirectory=$PSScriptRoot" -classpath "$PSScriptRoot\.mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain clean test
}
if ($LASTEXITCODE -ne 0) {
    Write-Error "Falha na compilacao ou nos testes do Maven."
}

Write-Host "=== [4/5] Validando execucao principal e geracao da pasta data/ ===" -ForegroundColor Cyan
& java -cp "target\classes" com.rufood.Main --cli
$arquivosDados = @("data\usuarios.txt", "data\cardapios.txt", "data\cupons.txt", "data\pedidos.txt", "docs\relatorio_tecnico.pdf", "docs\diagrama_classes.md", "docs\diagrama_classes.puml")
foreach ($dado in $arquivosDados) {
    if (-not (Test-Path $dado)) {
        Write-Error "Arquivo obrigatorio da base pre-preenchida ausente: $dado"
    }
}
Write-Host "OK: Base de dados pre-preenchida validada em data/." -ForegroundColor Green

Write-Host "=== [5/5] Gerando pacote ZIP de entrega ===" -ForegroundColor Cyan
$nomeZip = Join-Path (Split-Path $PSScriptRoot -Parent) "RUFood_DaviSantos_202565136AC.zip"
if (Test-Path $nomeZip) {
    Remove-Item -Force $nomeZip
}
$itensEntrega = @("src", "data", "docs", ".mvn", "pom.xml", "mvnw", "mvnw.cmd", "README.md", "verificar_entrega.ps1", "verificar_entrega.sh")
Compress-Archive -Path $itensEntrega -DestinationPath $nomeZip -Force
Write-Host "SUCESSO: Pacote de entrega gerado em $nomeZip" -ForegroundColor Green
