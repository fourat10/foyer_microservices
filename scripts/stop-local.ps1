<#
.SYNOPSIS
  Arrête les applications lancées par start-local.ps1 ; -AvecDocker arrête aussi les conteneurs.
#>
param(
    [switch]$AvecDocker
)

$racine = Split-Path -Parent $PSScriptRoot
$fichierPids = Join-Path $racine "logs\pids.txt"

if (Test-Path $fichierPids) {
    foreach ($id in Get-Content $fichierPids) {
        $processus = Get-Process -Id $id -ErrorAction SilentlyContinue
        if ($processus) {
            Stop-Process -Id $id -Force
            Write-Host "arrêté : pid $id"
        }
    }
    Remove-Item $fichierPids
} else {
    Write-Host "Aucune application lancée par start-local.ps1"
}

if ($AvecDocker) {
    docker compose -f (Join-Path $racine "docker-compose.yml") stop
}
