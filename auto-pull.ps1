# Hermes Auto-Pull Script for falfmods-intellij
# Place this in the repo root folder on your other PC
# Runs silently - only pulls when there are new changes

param(
    [switch]$Install,
    [switch]$Uninstall
)

$REPO_DIR = Split-Path -Parent $MyInvocation.MyCommand.Path
$LOG_FILE = "$env:USERPROFILE\.hermes-autopull.log"

function Write-Log {
    param([string]$Message)
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    "$timestamp - $Message" | Out-File -Append -FilePath $LOG_FILE
}

# Find git.exe
function Find-Git {
    $candidates = @(
        "C:\Program Files\Git\cmd\git.exe"
        "C:\Program Files (x86)\Git\cmd\git.exe"
    )
    # Check GitHub Desktop installations
    $ghDesktop = Get-ChildItem "$env:LOCALAPPDATA\GitHubDesktop\app-*" -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending
    if ($ghDesktop) {
        $gitPath = Join-Path $ghDesktop[0].FullName "resources\app\git\cmd\git.exe"
        if (Test-Path $gitPath) { $candidates += $gitPath }
    }
    # PATH lookup
    $pathGit = (Get-Command git -ErrorAction SilentlyContinue).Source
    if ($pathGit) { $candidates += $pathGit }

    foreach ($candidate in $candidates) {
        if ($candidate -and (Test-Path $candidate)) {
            return $candidate
        }
    }
    return $null
}

$GIT = Find-Git
if (-not $GIT) {
    Write-Log "ERROR: git not found!"
    exit 1
}

Write-Log "Using git: $GIT"
Write-Log "Repo: $REPO_DIR"

function Test-NewCommits {
    try {
        # Ensure we're on main branch
        & $GIT -C $REPO_DIR checkout main 2>&1 | Out-Null
        # Fetch
        $fetch = & $GIT -C $REPO_DIR fetch origin 2>&1
        if ($LASTEXITCODE -ne 0) {
            Write-Log "Fetch failed: $fetch"
            return $false
        }
        # Check if behind
        $behind = & $GIT -C $REPO_DIR rev-list --count HEAD..origin/main 2>&1
        if ($LASTEXITCODE -eq 0 -and [int]$behind -gt 0) {
            Write-Log "Behind by $behind commit(s)"
            return $true
        }
        return $false
    } catch {
        Write-Log "Error: $_"
        return $false
    }
}

function Update-Repo {
    Write-Log "Pulling..."
    $result = & $GIT -C $REPO_DIR pull origin main 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Log "OK"
    } else {
        Write-Log "FAILED: $result"
    }
}

if ($Install) {
    $taskName = "HermesAutoPull-falfmods"
    $scriptPath = $MyInvocation.MyCommand.Path
    $action = New-ScheduledTaskAction -Execute "powershell.exe" -Argument "-WindowStyle Hidden -NoProfile -ExecutionPolicy Bypass -File `"$scriptPath`""
    # Run at USER logon, not system startup
    $trigger = New-ScheduledTaskTrigger -AtLogOn
    $settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable
    Register-ScheduledTask -TaskName $taskName -Action $action -Trigger $trigger -Settings $settings -RunLevel Limited -Force
    Write-Host "Installed! Runs at user logon. Log: $LOG_FILE"
    exit
}

if ($Uninstall) {
    Unregister-ScheduledTask -TaskName "HermesAutoPull-falfmods" -Confirm:$false 2>$null
    Write-Host "Uninstalled."
    exit
}

Write-Log "Auto-pull started"
while ($true) {
    if (Test-NewCommits) {
        Update-Repo
    }
    Start-Sleep -Seconds 60
}