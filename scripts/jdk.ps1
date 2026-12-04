# Dot-source this file to run Gradle with a Java 25 JDK (every target builds with it; 1.21.11 compiles for Java 21).
# Uses JAVA_HOME when it already points at a JDK 25, otherwise the newest JDK 25 in the usual install folders.

function Use-Jdk25 {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    foreach ($root in @((Join-Path $env:USERPROFILE '.jdks'), 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java')) {
        if (Test-Path -LiteralPath $root) {
            $candidates += @(Get-ChildItem -LiteralPath $root -Directory -Filter 'jdk-25*' | Sort-Object Name -Descending | ForEach-Object FullName)
        }
    }
    foreach ($jdk in $candidates) {
        $release = Join-Path $jdk 'release'
        if ((Test-Path -LiteralPath (Join-Path $jdk 'bin\java.exe')) -and (Test-Path -LiteralPath $release) -and
            (Select-String -LiteralPath $release -Pattern '^JAVA_VERSION="25' -Quiet)) {
            $env:JAVA_HOME = $jdk
            $env:PATH = "$jdk\bin;$env:PATH"
            return
        }
    }
    throw 'No Java 25 JDK found. Install one (for example Eclipse Temurin 25) or point JAVA_HOME at it.'
}
