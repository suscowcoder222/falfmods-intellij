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

# Find git.exe - GitHub Desktop bundles its own
function Find-Git {
    $candidates = @(
        # GitHub Desktop bundled git
        Join-Path $env:LOCALAPPDATA "GitHubDesktop\app-*\resources\app\git\cmd\git.exe"
        # Standalone Git for Windows
        "C:\Program Files\Git\cmd\git.exe"
        "C:\Program Files (x86)\Git\cmd\git.exe"
        # PATH lookup
        (Get-Command git -ErrorAction SilentlyContinue).Source
    )

    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path $candidate)) {
            return $candidate
        }
        # Handle wildcard for GitHub Desktop version folder
        if ($candidate -like '*app-*') {
            $base = $candidate -replace 'app-\*\\.*', ''
            $matches = Get-ChildItem "$base\app-*" -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending
            if ($matches) {
                $gitPath = Join-Path $matches[0].FullName "resources\app\git\cmd\git.exe"
                if (Test-Path $gitPath) {
                    return $gitPath
                }
            }
        }
    }
    return $null
}

$GIT = Find-Git
if (-not $GIT) {
    Write-Log "ERROR: git not found! Install Git or GitHub Desktop."
    exit 1
}

Write-Log "Using git: $GIT"

function Test-NewCommits {
    try {
        # Fetch without changing local files - very lightweight
        $fetch = & $GIT -C $REPO_DIR fetch origin 2>&1
        if ($LASTEXITCODE -ne 0) {
            Write-Log "Fetch failed: $fetch"
            return $false
        }

        # Check if we're behind origin/main
        $behind = & $GIT -C $REPO_DIR rev-list --count HEAD..origin/main 2>&1
        if ($LASTEXITCODE -eq 0 -and [int]$behind -gt 0) {
            Write-Log "Behind by $behind commit(s)"
            return $true
        }
        return $false
    } catch {
        Write-Log "Error checking commits: $_"
        return $false
    }
}

function Update-Repo {
    Write-Log "New commits found, pulling..."
    $result = & $GIT -C $REPO_DIR pull origin main 2>&1
    $result | Out-File -Append -FilePath $LOG_FILE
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
    $action = New-ScheduledTaskAction -Execute "powershell.exe" -Argument "-WindowStyle Hidden -NoProfile -ExecutionPolicy Bypass -File `"$scriptPath`""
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
Write-Log "Auto-pull started for $REPO_DIR"
while ($true) {
    if (Test-NewCommits) {
        Update-Repo
    }
    Start-Sleep -Seconds 60
}