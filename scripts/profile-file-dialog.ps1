# Copyright (C) 2026 Les contributeurs de Maths11 - https://github.com/toto42perso-droid/Maths11
# Part of Maths11, a derivative work of MathEOS. Distributed under the GNU General Public License
# version 3 with the additional terms of MathEOS (see LICENSE.TXT and LICENSE_FR.TXT).

# Explorer-style Open / Save dialog for Maths11 profiles. Called by Maths11 (WindowsProfileDialog.java).
# Only -Mode and -ResultPath are required: an empty folder, file name, title or filter must never stop the dialog.
param(
    [Parameter(Mandatory = $true)][ValidateSet('Open', 'Save')][string]$Mode,
    [AllowEmptyString()][string]$InitialDirectory = '',
    [AllowEmptyString()][string]$FileName = '',
    [AllowEmptyString()][string]$Title = '',
    [AllowEmptyString()][string]$Filter = '',
    [Parameter(Mandatory = $true)][string]$ResultPath,
    # Automatic checks only: prepare the dialog, write its settings to ResultPath and leave without showing it.
    [switch]$CheckOnly
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms

$dialog = if ($Mode -eq 'Save') {
    New-Object System.Windows.Forms.SaveFileDialog
} else {
    New-Object System.Windows.Forms.OpenFileDialog
}

try {
    if ([string]::IsNullOrWhiteSpace($Title)) { $Title = 'Maths11' }
    if ([string]::IsNullOrWhiteSpace($Filter)) { $Filter = 'Maths11 (*.mts;*.bmc)|*.mts;*.bmc' }
    $dialog.Title = $Title
    try {
        $dialog.Filter = $Filter
    } catch {
        # A malformed filter must not prevent the user from choosing a file.
        $dialog.Filter = 'Maths11 (*.mts;*.bmc)|*.mts;*.bmc'
    }
    $dialog.FilterIndex = 1
    $dialog.AutoUpgradeEnabled = $true
    $dialog.CheckPathExists = $true
    $dialog.RestoreDirectory = $true
    if ($InitialDirectory -and (Test-Path -LiteralPath $InitialDirectory -PathType Container)) {
        $dialog.InitialDirectory = $InitialDirectory
    }

    if ($Mode -eq 'Save') {
        if ($FileName) { $dialog.FileName = $FileName }
        $dialog.DefaultExt = 'mts'
        $dialog.AddExtension = $true
        $dialog.OverwritePrompt = $true
    } else {
        $dialog.CheckFileExists = $true
        $dialog.Multiselect = $false
    }

    $encoding = New-Object System.Text.UTF8Encoding $false
    if ($CheckOnly) {
        $settings = @($Mode, $dialog.Title, $dialog.FileName, $dialog.InitialDirectory, $dialog.Filter) -join "`n"
        [System.IO.File]::WriteAllText($ResultPath, $settings, $encoding)
    } elseif ($dialog.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) {
        [System.IO.File]::WriteAllText($ResultPath, $dialog.FileName, $encoding)
    }
} finally {
    $dialog.Dispose()
}
