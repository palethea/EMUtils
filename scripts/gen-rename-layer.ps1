param(
    [string] $Version = '1.21.11'
)

# Writes gradle/mappings/<version>-to-26x.tiny from gradle/mappings/<version>-renames.txt (#279).
# The rename list names 1.21.11 classes and members by their Mojang names and gives each its 26.x name;
# scripts/RenameLayer.java turns that into an official -> named layer that build.gradle stacks on Mojang's
# official mappings, covering every override of a renamed method. Rerun it after editing the rename list.

$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$renames = Join-Path $repo "gradle\mappings\$Version-renames.txt"
$output = Join-Path $repo "gradle\mappings\$Version-to-26x.tiny"
if (-not (Test-Path -LiteralPath $renames)) { throw "No rename list at $renames" }

$temp = Join-Path ([System.IO.Path]::GetTempPath()) "emutils-renames-$Version"
New-Item -ItemType Directory -Force -Path $temp | Out-Null
$jar = Join-Path $temp 'client.jar'
$mappings = Join-Path $temp 'client_mappings.txt'

$manifest = Invoke-RestMethod 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json'
$entry = $manifest.versions | Where-Object { $_.id -eq $Version } | Select-Object -First 1
if (-not $entry) { throw "Minecraft $Version is not in Mojang's version manifest" }
$versionMeta = Invoke-RestMethod $entry.url

foreach ($download in @(@{ Meta = $versionMeta.downloads.client; File = $jar }, @{ Meta = $versionMeta.downloads.client_mappings; File = $mappings })) {
    $current = if (Test-Path -LiteralPath $download.File) { (Get-FileHash -LiteralPath $download.File -Algorithm SHA1).Hash.ToLowerInvariant() } else { '' }
    if ($current -ne $download.Meta.sha1) {
        Write-Host "Downloading $(Split-Path -Leaf $download.File) for Minecraft $Version..."
        Invoke-WebRequest -Uri $download.Meta.url -OutFile $download.File
        $hash = (Get-FileHash -LiteralPath $download.File -Algorithm SHA1).Hash.ToLowerInvariant()
        if ($hash -ne $download.Meta.sha1) { throw "SHA-1 mismatch for $($download.File): $hash, expected $($download.Meta.sha1)" }
    }
}

& java (Join-Path $PSScriptRoot 'RenameLayer.java') $renames $mappings $jar $output
if ($LASTEXITCODE -ne 0) { throw "RenameLayer failed" }
