# Copyright (C) 2026 Les contributeurs de Maths11 - https://github.com/toto42perso-droid/Maths11
# Part of Maths11, a derivative work of MathEOS. Distributed under the GNU General Public License
# version 3 with the additional terms of MathEOS (see LICENSE.TXT and LICENSE_FR.TXT).

param(
    [Parameter(Mandatory = $true)][ValidateSet('Open', 'Save')][string]$Mode,
    [Parameter(Mandatory = $true)][string]$InitialDirectory,
    [Parameter(Mandatory = $true)][string]$FileName,
    [Parameter(Mandatory = $true)][string]$Title,
    [Parameter(Mandatory = $true)][string]$Filter,
    [Parameter(Mandatory = $true)][string]$ResultPath
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms

$dialog = if ($Mode -eq 'Save') {
    New-Object System.Windows.Forms.SaveFileDialog
} else {
    New-Object System.Windows.Forms.OpenFileDialog
}

try {
    $dialog.Title = $Title
    $dialog.Filter = $Filter
    $dialog.FilterIndex = 1
    $dialog.AutoUpgradeEnabled = $true
    $dialog.CheckPathExists = $true
    $dialog.RestoreDirectory = $true
    if (Test-Path -LiteralPath $InitialDirectory -PathType Container) {
        $dialog.InitialDirectory = $InitialDirectory
    }

    if ($Mode -eq 'Save') {
        $dialog.FileName = $FileName
        $dialog.DefaultExt = 'mts'
        $dialog.AddExtension = $true
        $dialog.OverwritePrompt = $true
    } else {
        $dialog.CheckFileExists = $true
        $dialog.Multiselect = $false
    }

    if ($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
        $encoding = [System.Text.UTF8Encoding]::new($false)
        [System.IO.File]::WriteAllText($ResultPath, $dialog.FileName, $encoding)
    }
} finally {
    $dialog.Dispose()
}
