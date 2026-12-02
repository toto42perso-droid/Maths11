# Maths11 - mesure de la stabilite, de la memoire, du processeur et de la batterie sous Windows.
#
# Copyright (C) 2026 Les contributeurs de Maths11 - https://github.com/toto42perso-droid/Maths11
# Part of Maths11, a derivative work of MathEOS. Distributed under the GNU General Public License
# version 3 with the additional terms of MathEOS (see LICENSE.TXT and LICENSE_FR.TXT).
#
# Lance Maths11 en mode diagnostic (ou s'attache a un Maths11 deja lance avec -ProcessId), puis releve
# a intervalle regulier la memoire et le temps processeur du processus et l'etat de la batterie.
# Les releves sont ecrits dans un fichier CSV ; un resume est affiche et enregistre a la fin.
#
# Exemples (depuis le dossier portable) :
#   powershell -ExecutionPolicy Bypass -File scripts\measure-windows.ps1 -DurationSeconds 1800
#   powershell -ExecutionPolicy Bypass -File scripts\measure-windows.ps1 -DurationSeconds 600 -ProfilePath C:\Users\moi\Documents\eleve.mts
#
# Ce fichier reste volontairement en ASCII : Windows PowerShell 5.1 lit les scripts sans BOM en ANSI.

[CmdletBinding()]
param(
    # Duree totale de la mesure, en secondes.
    [int]$DurationSeconds = 600,
    # Intervalle entre deux releves, en secondes.
    [int]$IntervalSeconds = 5,
    # Profil .mts a ouvrir au lancement (facultatif).
    [string]$ProfilePath = '',
    # Dossier ou ecrire les fichiers de mesure (par defaut : Documents\Maths11-mesures).
    [string]$OutputFolder = '',
    # Options supplementaires pour Java, par exemple '-Dmaths11.theme.systeme=sombre'.
    [string[]]$JavaOptions = @(),
    # Mesurer un Maths11 deja lance au lieu d'en lancer un.
    [int]$ProcessId = 0,
    # Fermer Maths11 a la fin de la mesure (essais automatiques uniquement : le travail non enregistre est perdu).
    [switch]$StopAtEnd,
    # Enregistrer une capture de l'ecran principal a la fin de la mesure.
    [string]$ScreenshotPath = '',
    # Enregistrer la sortie console de Maths11 dans ce fichier (les erreurs vont dans le meme nom suivi de .err).
    [string]$ConsoleLog = ''
)

$ErrorActionPreference = 'Stop'
if ($DurationSeconds -lt 1) { throw 'DurationSeconds doit etre superieur ou egal a 1.' }
if ($IntervalSeconds -lt 1) { throw 'IntervalSeconds doit etre superieur ou egal a 1.' }

$root = Split-Path -Parent $PSScriptRoot
if (-not $OutputFolder) {
    $OutputFolder = Join-Path ([Environment]::GetFolderPath('MyDocuments')) 'Maths11-mesures'
}
New-Item -ItemType Directory -Force -Path $OutputFolder | Out-Null
$OutputFolder = (Resolve-Path $OutputFolder).Path
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$csvPath = Join-Path $OutputFolder "windows-$stamp-mesures.csv"
$summaryPath = Join-Path $OutputFolder "windows-$stamp-resume.txt"

function Get-BatteryState {
    # Renvoie la charge (en pourcentage) et l'alimentation, ou des valeurs vides sur un PC sans batterie.
    $state = @{ Percent = $null; OnBattery = $null }
    try {
        $battery = Get-CimInstance -ClassName Win32_Battery -ErrorAction Stop | Select-Object -First 1
        if ($null -ne $battery) {
            $state.Percent = [int]$battery.EstimatedChargeRemaining
            # BatteryStatus 1 = la batterie se decharge ; les autres valeurs correspondent au secteur.
            $state.OnBattery = [int]($battery.BatteryStatus -eq 1)
        }
    } catch {
        # WMI indisponible : la batterie n'est simplement pas relevee.
    }
    return $state
}

$launched = $false
if ($ProcessId -gt 0) {
    $process = Get-Process -Id $ProcessId -ErrorAction Stop
} else {
    $jar = Join-Path $root 'Maths11.jar'
    if (-not (Test-Path $jar)) { throw "Maths11.jar est introuvable dans $root. Lance ce script depuis le dossier portable." }
    $java = Join-Path $root 'runtime\bin\java.exe'
    if (-not (Test-Path $java)) { $java = 'java' }
    $arguments = @('-Dfile.encoding=UTF-8', '-Dmaths11.diagnostic=true', "-Dmaths11.diagnostic.dossier=`"$OutputFolder`"")
    $arguments += $JavaOptions
    $arguments += @('-jar', "`"$jar`"")
    if ($ProfilePath) { $arguments += "`"$((Resolve-Path $ProfilePath).Path)`"" }
    $start = @{ FilePath = $java; ArgumentList = $arguments; WorkingDirectory = $root; PassThru = $true }
    if ($ConsoleLog) {
        $start.RedirectStandardOutput = $ConsoleLog
        $start.RedirectStandardError = "$ConsoleLog.err"
    }
    $process = Start-Process @start
    # Garder le handle ouvert : sans cela le code de sortie n'est plus lisible apres l'arret du processus.
    $null = $process.Handle
    $launched = $true
}
Write-Host "Mesure de Maths11 (processus $($process.Id)) pendant $DurationSeconds s, un releve toutes les $IntervalSeconds s."
Write-Host "Releves : $csvPath"

$cores = [Environment]::ProcessorCount
'horodatage,duree_s,memoire_travail_mo,memoire_privee_mo,cpu_pct_un_coeur,fils,handles,batterie_pct,sur_batterie' |
    Set-Content -Path $csvPath -Encoding ASCII

$watch = [System.Diagnostics.Stopwatch]::StartNew()
$previousCpu = $null
$previousTime = $null
$samples = 0
$cpuSum = 0.0
$cpuCount = 0
$peakWorkingSet = 0.0
$peakPrivate = 0.0
$firstBattery = $null
$lastBattery = $null
$alwaysOnBattery = $true
$exitedEarly = $false
$invariant = [System.Globalization.CultureInfo]::InvariantCulture

while ($watch.Elapsed.TotalSeconds -lt $DurationSeconds) {
    $process.Refresh()
    if ($process.HasExited) { $exitedEarly = $true; break }

    $now = $watch.Elapsed.TotalSeconds
    $cpu = $process.TotalProcessorTime.TotalSeconds
    $cpuPercent = ''
    if ($null -ne $previousCpu -and $now -gt $previousTime) {
        $value = 100.0 * ($cpu - $previousCpu) / ($now - $previousTime)
        $cpuSum += $value
        $cpuCount++
        $cpuPercent = $value.ToString('F1', $invariant)
    }
    $previousCpu = $cpu
    $previousTime = $now

    $workingSet = $process.WorkingSet64 / 1MB
    $private = $process.PrivateMemorySize64 / 1MB
    if ($workingSet -gt $peakWorkingSet) { $peakWorkingSet = $workingSet }
    if ($private -gt $peakPrivate) { $peakPrivate = $private }

    $battery = Get-BatteryState
    if ($null -ne $battery.Percent) {
        if ($null -eq $firstBattery) { $firstBattery = $battery.Percent }
        $lastBattery = $battery.Percent
        if ($battery.OnBattery -ne 1) { $alwaysOnBattery = $false }
    }

    $line = @(
        (Get-Date -Format 'yyyy-MM-ddTHH:mm:ss'),
        [int]$now,
        $workingSet.ToString('F1', $invariant),
        $private.ToString('F1', $invariant),
        $cpuPercent,
        $process.Threads.Count,
        $process.HandleCount,
        $battery.Percent,
        $battery.OnBattery
    ) -join ','
    Add-Content -Path $csvPath -Value $line -Encoding ASCII
    $samples++

    Start-Sleep -Seconds $IntervalSeconds
}
$elapsed = $watch.Elapsed.TotalSeconds

if ($ScreenshotPath) {
    try {
        Add-Type -AssemblyName System.Windows.Forms
        Add-Type -AssemblyName System.Drawing
        $bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
        $bitmap = New-Object System.Drawing.Bitmap $bounds.Width, $bounds.Height
        $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
        $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
        $bitmap.Save($ScreenshotPath, [System.Drawing.Imaging.ImageFormat]::Png)
        $graphics.Dispose()
        $bitmap.Dispose()
        Write-Host "Capture d'ecran : $ScreenshotPath"
    } catch {
        Write-Warning "Capture d'ecran impossible : $($_.Exception.Message)"
    }
}

$exitCode = ''
if ($exitedEarly) {
    try { $exitCode = $process.ExitCode } catch { $exitCode = 'inconnu' }
} elseif ($StopAtEnd -and $launched) {
    # Fermeture normale d'abord, pour que Maths11 ecrive son propre resume ; arret force en dernier recours.
    $closed = $false
    try { $closed = $process.CloseMainWindow() } catch { $closed = $false }
    if (-not $closed -or -not $process.WaitForExit(15000)) {
        Stop-Process -Id $process.Id -Force -ErrorAction SilentlyContinue
    }
}

$cpuAverage = ''
$cpuAverageTotal = ''
if ($cpuCount -gt 0) {
    $cpuAverage = ($cpuSum / $cpuCount).ToString('F1', $invariant)
    $cpuAverageTotal = ($cpuSum / $cpuCount / $cores).ToString('F2', $invariant)
}
$batteryDrop = ''
$batteryPerHour = ''
if ($null -ne $firstBattery -and $null -ne $lastBattery -and $alwaysOnBattery -and $elapsed -gt 0) {
    $batteryDrop = $firstBattery - $lastBattery
    $batteryPerHour = ($batteryDrop * 3600.0 / $elapsed).ToString('F1', $invariant)
}

$summary = @(
    'Maths11 - resume de la mesure Windows',
    "duree_s=$([int]$elapsed)",
    "releves=$samples",
    "coeurs=$cores",
    "arret_inattendu=$([int]$exitedEarly)",
    "code_de_sortie=$exitCode",
    "memoire_travail_max_mo=$($peakWorkingSet.ToString('F1', $invariant))",
    "memoire_privee_max_mo=$($peakPrivate.ToString('F1', $invariant))",
    "cpu_moyen_pct_un_coeur=$cpuAverage",
    "cpu_moyen_pct_machine=$cpuAverageTotal",
    "batterie_debut_pct=$firstBattery",
    "batterie_fin_pct=$lastBattery",
    "sur_batterie_tout_le_long=$([int]($alwaysOnBattery -and $null -ne $firstBattery))",
    "batterie_perdue_pct=$batteryDrop",
    "batterie_perdue_pct_par_heure=$batteryPerHour"
)
$summary | Set-Content -Path $summaryPath -Encoding ASCII
$summary | ForEach-Object { Write-Host $_ }
Write-Host "Resume : $summaryPath"

if ($exitedEarly) {
    Write-Warning 'Maths11 s est arrete avant la fin de la mesure.'
    exit 3
}
exit 0
