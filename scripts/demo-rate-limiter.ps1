<#
.SYNOPSIS
  Démonstration du Rate Limiter de reservation-service : N requêtes simultanées pour une limite de 5 par seconde.

.DESCRIPTION
  Avec 10 requêtes envoyées en même temps : 5 sont acceptées (HTTP 200), 5 sont refusées (HTTP 429).

.EXAMPLE
  .\scripts\demo-rate-limiter.ps1 -IdChambre 1
#>
param(
    [Parameter(Mandatory = $true)][long]$IdChambre,
    [int]$Requetes = 10,
    [string]$Passerelle = "http://localhost:8222",
    [string]$Utilisateur = "admin",
    [string]$MotDePasse = "admin123"
)

Add-Type -AssemblyName System.Net.Http
# .NET Framework n'ouvre que 2 connexions simultanées par serveur par défaut : les requêtes partiraient une par une
[System.Net.ServicePointManager]::DefaultConnectionLimit = 50

$client = New-Object System.Net.Http.HttpClient
$jeton = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${Utilisateur}:${MotDePasse}"))
$client.DefaultRequestHeaders.Authorization = New-Object System.Net.Http.Headers.AuthenticationHeaderValue("Basic", $jeton)

$url = "$Passerelle/api/reservations/chambres/$IdChambre/disponibilite"
Write-Host "$Requetes requêtes simultanées vers $url (limite : 5 par seconde)"

$taches = [System.Threading.Tasks.Task[]] (1..$Requetes | ForEach-Object { $client.GetAsync($url) })
[System.Threading.Tasks.Task]::WaitAll($taches)

$taches | ForEach-Object { [int]$_.Result.StatusCode } | Group-Object | Sort-Object Name | ForEach-Object {
    $libelle = if ($_.Name -eq "429") { "refusée(s) par le Rate Limiter" } else { "acceptée(s)" }
    Write-Host ("  HTTP {0} : {1} {2}" -f $_.Name, $_.Count, $libelle)
}
$client.Dispose()
