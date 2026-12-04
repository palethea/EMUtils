param(
    [string[]] $Versions,
    [switch] $Latest,
    [int] $TimeoutSeconds = 240
)

$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
. (Join-Path $PSScriptRoot 'jdk.ps1')
Use-Jdk25

. (Join-Path $PSScriptRoot 'mc-versions.ps1')
$supportedVersions = Get-SupportedMcVersions
$latestVersion = $supportedVersions[-1]
if ($Latest) {
    $Versions = @($latestVersion)
}
elseif (-not $Versions -or $Versions.Count -eq 0) {
    $Versions = $supportedVersions
}

$logDir = Join-Path $repo 'build\launch-smoke-logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

function Show-LogTail {
    param(
        [string] $Path,
        [int] $Lines = 120
    )

    if (Test-Path -LiteralPath $Path) {
        Write-Host ""
        Write-Host "---- $Path tail ----"
        Get-Content -LiteralPath $Path -Tail $Lines
    }
}

function Invoke-SmokeLaunch {
    param(
        [string] $Version,
        [string] $Task,
        [string] $Name,
        [string] $LatestLog,
        [string[]] $Markers
    )

    $stdout = Join-Path $logDir "26x-$Version$Name.out.log"
    $stderr = Join-Path $logDir "26x-$Version$Name.err.log"
    Remove-Item -LiteralPath $stdout, $stderr -Force -ErrorAction SilentlyContinue

    $arguments = @(
        '-classpath', '.\gradle\wrapper\gradle-wrapper.jar',
        'org.gradle.wrapper.GradleWrapperMain',
        $Task,
        "-PmcFamily=26.x",
        "-PmcVersion=$Version",
        "-PemutilsSmokeLaunch=true",
        '--stacktrace'
    )

    $process = Start-Process `
        -FilePath 'java' `
        -ArgumentList $arguments `
        -NoNewWindow `
        -PassThru `
        -RedirectStandardOutput $stdout `
        -RedirectStandardError $stderr
    # Windows PowerShell only reports the exit code of a process whose handle was read while it ran.
    $null = $process.Handle

    if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
        Stop-Process -Id $process.Id -Force
        Show-LogTail $stdout
        Show-LogTail $stderr
        throw "Minecraft $Version$Name did not finish within $TimeoutSeconds seconds."
    }

    if ($process.ExitCode -ne 0) {
        Show-LogTail $stdout
        Show-LogTail $stderr
        throw "Minecraft $Version$Name failed with exit code $($process.ExitCode)."
    }

    foreach ($marker in $Markers) {
        $stdoutHasMarker = (Test-Path -LiteralPath $stdout) -and (Select-String -LiteralPath $stdout -SimpleMatch $marker -Quiet)
        $latestHasMarker = (Test-Path -LiteralPath $LatestLog) -and (Select-String -LiteralPath $LatestLog -SimpleMatch $marker -Quiet)
        if (-not ($stdoutHasMarker -or $latestHasMarker)) {
            Show-LogTail $stdout
            Show-LogTail $stderr
            Show-LogTail $LatestLog
            throw "Minecraft $Version$Name exited without '$marker'."
        }
    }
}

$worldMarker = 'EMUtils smoke launch verifier reached singleplayer world; stopping Minecraft.'

Push-Location $repo
try {
    foreach ($version in $Versions) {
        Write-Host "Launching Minecraft $version into a singleplayer test world with EMUtils smoke verifier..."
        Invoke-SmokeLaunch -Version $version -Task 'runClient' -Name '' `
            -LatestLog (Join-Path $repo "run\26x-smoke\$version\logs\latest.log") -Markers @($worldMarker)
        Write-Host "Minecraft $version reached a singleplayer world and shut down cleanly."

        # Obfuscated versions (1.21.11) also launch the real game with the remapped jar, as a launcher loads it,
        # with every mixin applied: names that didn't remap only fail there, never in the dev run (#279).
        if ($version -notmatch '^26\.') {
            Write-Host "Launching the real Minecraft $version with the remapped jar..."
            Invoke-SmokeLaunch -Version $version -Task 'prodSmokeClient' -Name ' (real game)' `
                -LatestLog (Join-Path $repo "run\26x-prod\$version\logs\latest.log") `
                -Markers @($worldMarker, 'EMUtils mixin audit passed.')
            Write-Host "The real Minecraft $version reached a singleplayer world with every mixin applied."
        }
    }
}
finally {
    Pop-Location
}

Write-Host "All requested 26.x singleplayer launch smoke tests passed."
