<#
.SYNOPSIS
  Lance l'infrastructure Docker puis les 8 applications (9 instances) en arrière-plan, dans le bon ordre.

.DESCRIPTION
  1. docker compose up -d : MySQL, Axon Server, Zipkin, Prometheus, Grafana
  2. config-server, puis eureka-server
  3. les services métier, dont 2 instances de chambre-service (8093 et 8094)
  4. api-gateway
  Chaque application écrit son journal dans logs\<module>-<port>.log ; leurs pid sont dans logs\pids.txt.

.EXAMPLE
  mvn -DskipTests package
  .\scripts\start-local.ps1
#>
param(
    [switch]$SansDocker,
    [string]$Java = ""
)

$ErrorActionPreference = "Stop"
$racine = Split-Path -Parent $PSScriptRoot
$logs = Join-Path $racine "logs"
New-Item -ItemType Directory -Force $logs | Out-Null
$fichierPids = Join-Path $logs "pids.txt"

if (-not $Java) {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
        $Java = Join-Path $env:JAVA_HOME "bin\java.exe"
    } else {
        $Java = "java"
    }
}

function Attendre-Sante([string]$nom, [int]$port, [int]$secondes = 240) {
    $limite = (Get-Date).AddSeconds($secondes)
    while ((Get-Date) -lt $limite) {
        try {
            $sante = Invoke-RestMethod -Uri "http://localhost:$port/actuator/health" -TimeoutSec 3
            if ($sante.status -eq "UP") {
                Write-Host ("  {0,-20} UP  (port {1})" -f $nom, $port) -ForegroundColor Green
                return
            }
        } catch {
            # pas encore prêt
        }
        Start-Sleep -Seconds 2
    }
    throw "$nom ne répond pas sur le port $port après $secondes s : voir logs\$nom-$port.log"
}

function Lancer([string]$module, [int]$port) {
    $jar = Get-ChildItem (Join-Path $racine "$module\target") -Filter "$module-*.jar" -ErrorAction SilentlyContinue |
            Select-Object -First 1
    if (-not $jar) {
        throw "Jar introuvable pour $module : lancez d'abord 'mvn -DskipTests package'"
    }
    $journal = Join-Path $logs "$module-$port.log"
    $processus = Start-Process -FilePath $Java -ArgumentList @("-jar", "`"$($jar.FullName)`"", "--server.port=$port") `
            -WorkingDirectory (Join-Path $racine $module) -RedirectStandardOutput $journal `
            -RedirectStandardError "$journal.err" -WindowStyle Hidden -PassThru
    Add-Content -Path $fichierPids -Value $processus.Id
    Write-Host ("  {0,-20} lancé (pid {1}, port {2})" -f $module, $processus.Id, $port)
}

if (-not $SansDocker) {
    Write-Host "Infrastructure Docker..." -ForegroundColor Cyan
    # docker écrit sa progression sur stderr : PowerShell 5.1 ne doit pas la prendre pour une erreur
    $ErrorActionPreference = "Continue"
    docker compose -f (Join-Path $racine "docker-compose.yml") up -d 2>&1 | ForEach-Object { "  $_" }
    $codeDocker = $LASTEXITCODE
    $ErrorActionPreference = "Stop"
    if ($codeDocker -ne 0) { throw "docker compose up a échoué (code $codeDocker) : Docker Desktop est-il lancé ?" }
    Write-Host "  attente de MySQL..."
    $limite = (Get-Date).AddSeconds(120)
    while ((docker inspect --format "{{.State.Health.Status}}" foyer-mysql) -ne "healthy") {
        if ((Get-Date) -gt $limite) { throw "MySQL n'est pas prêt après 120 s" }
        Start-Sleep -Seconds 2
    }
}

# Le Config Server lit config-repo directement : une modification s'applique sans recompiler
$env:CONFIG_REPO_LOCATION = "file:../config-repo/"

Write-Host "Config Server et Eureka..." -ForegroundColor Cyan
Lancer "config-server" 8888
Attendre-Sante "config-server" 8888
Lancer "eureka-server" 8761
Attendre-Sante "eureka-server" 8761

Write-Host "Services métier..." -ForegroundColor Cyan
$services = @(
    @("foyer-service", 8092), @("etudiant-service", 8095), @("universite-service", 8091),
    @("chambre-service", 8093), @("chambre-service", 8094), @("reservation-service", 8096)
)
foreach ($service in $services) { Lancer $service[0] $service[1] }
foreach ($service in $services) { Attendre-Sante $service[0] $service[1] }

Write-Host "Passerelle..." -ForegroundColor Cyan
Lancer "api-gateway" 8222
Attendre-Sante "api-gateway" 8222

Write-Host ""
Write-Host "Tout est démarré." -ForegroundColor Green
Write-Host "  Passerelle (API)  http://localhost:8222/api/...   (admin / admin123)"
Write-Host "  Swagger           http://localhost:8222/swagger-ui.html"
Write-Host "  Eureka            http://localhost:8761"
Write-Host "  Axon Server       http://localhost:8024"
Write-Host "  Zipkin            http://localhost:9411"
Write-Host "  Prometheus        http://localhost:9091/targets"
Write-Host "  Grafana           http://localhost:3001  (tableau 'Foyer microservices')"
Write-Host "Arrêt : .\scripts\stop-local.ps1"
