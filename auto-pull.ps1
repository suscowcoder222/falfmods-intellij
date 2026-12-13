# Hermes Auto-Pull Script for falfmods-intellij
# Place this in the repo root folder on your other PC
# Runs silently - only pulls when there are new changes

param(
    [switch]$Install,
    [switch]$Uninstall
)

$REPO_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$LOG_FILE = "$env:TEMP\hermes-autopull.log"

function Write-Log {
    param([string]$Message)
    $timestamp = Get-Date -Format "HH:mm:ss"
    "$timestamp - $Message" | Out-File -Append -FilePath $LOG_FILE
}

function Test-NewCommits {
    try {
        # Fetch without changing local files - very lightweight
        $fetch = git -C $REPO_DIR fetch origin 2>&1
        if ($LASTEXITCODE -ne 0) { return $false }

        # Check if we're behind origin/main
        $behind = git -C $REPO_DIR rev-list --count HEAD..origin/main 2>&1
        if ($LASTEXITCODE -eq 0 -and [int]$behind -gt 0) {
            return $true
        }
        return $false
    } catch {
        return $false
    }
}

function Update-Repo {
    Write-Log "New commits found, pulling..."
    git -C $REPO_DIR pull origin main 2>&1 | Out-File -Append -FilePath $LOG_FILE
    if ($LASTEXITCODE -eq 0) {
        Write-Log "Pull successful!"
    } else {
        Write-Log "Pull failed - check git status"
    }
}

# Install mode - adds to startup
if ($Install) {
    $taskName = "HermesAutoPull-falfmods"
    $scriptPath = $MyInvocation.MyCommand.Path
    $action = New-ScheduledTaskAction -Execute "powershell.exe" -Argument "-WindowStyle Hidden -NoProfile -File `"$scriptPath`""
    $trigger = New-ScheduledTaskTrigger -AtStartup
    $settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable
    Register-ScheduledTask -TaskName $taskName -Action $action -Trigger $trigger -Settings $settings -RunLevel Limited -Force
    Write-Host "Auto-pull installed! Runs at startup. Log: $LOG_FILE"
    exit
}

if ($Uninstall) {
    Unregister-ScheduledTask -TaskName "HermesAutoPull-falfmods" -Confirm:$false 2>$null
    Write-Host "Auto-pull uninstalled."
    exit
}

# Main loop - runs in background
Write-Log "Auto-pull started"
while ($true) {
    if (Test-NewCommits) {
        Update-Repo
    }
    Start-Sleep -Seconds 60
}