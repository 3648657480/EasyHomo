param(
    [string]$Version = '0.1.0',
    [string]$Label = 'mvp',
    [string]$IncomingDirectory = ''
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$releaseRoot = Join-Path $repoRoot 'build\release'
$stage = Join-Path $releaseRoot "easyhomo-$Version-$Label"
$zip = Join-Path $releaseRoot "easyhomo-$Version-$Label.zip"

function Require-Jar([string]$Path) {
    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "Missing release JAR: $Path"
    }
    return (Get-Item -LiteralPath $Path)
}

$forgeVersions = @('1.12.2', '1.16.5', '1.18.2', '1.19.2', '1.19.4', '1.20.1')
if ([string]::IsNullOrWhiteSpace($IncomingDirectory)) {
    $forge = foreach ($mcVersion in $forgeVersions) {
        Require-Jar (Join-Path $repoRoot "platforms\forge-$mcVersion\build\libs\easyhomo-forge-$mcVersion-$Version.jar")
    }

    $fabric = @(Get-ChildItem (Join-Path $repoRoot 'platforms\fabric\versions') -Directory -Filter '*-fabric' | ForEach-Object {
        $mc = $_.Name.Substring(0, $_.Name.Length - '-fabric'.Length)
        if ($mc -eq '1.16') { return }
        $jar = Join-Path $_.FullName "build\libs\easyhomo-fabric-$Version+$mc.jar"
        if (Test-Path -LiteralPath $jar -PathType Leaf) { Get-Item -LiteralPath $jar }
    })

    $neoforge = @(Get-ChildItem (Join-Path $repoRoot 'platforms\neoforge\versions') -Directory -Filter '*-neoforge' | ForEach-Object {
        $mc = $_.Name.Substring(0, $_.Name.Length - '-neoforge'.Length)
        $jar = Join-Path $_.FullName "build\libs\easyhomo-neoforge-$Version+$mc.jar"
        if (Test-Path -LiteralPath $jar -PathType Leaf) { Get-Item -LiteralPath $jar }
    })
} else {
    $incomingRoot = (Resolve-Path -LiteralPath $IncomingDirectory).Path
    $jars = @(Get-ChildItem -LiteralPath $incomingRoot -Recurse -File -Filter '*.jar' |
        Where-Object { $_.Name -notmatch '-(sources|javadoc)\.jar$' })
    $fabricVersions = @(Select-String -Path (Join-Path $repoRoot 'platforms\fabric\settings.gradle.kts') -Pattern '^\s*match\("([^"]+)"' |
        ForEach-Object { $_.Matches[0].Groups[1].Value } | Where-Object { $_ -ne '1.16' })
    $neoforgeVersions = @('1.20.4', '1.20.6', '1.21.1', '1.21.4', '1.21.8', '1.21.11', '26.1.2', '26.3')

    function Select-ExpectedJar([string]$ExpectedName) {
        $found = @($script:jars | Where-Object { $_.Name -eq $ExpectedName })
        if ($found.Count -ne 1) { throw "Expected one $ExpectedName, found $($found.Count)" }
        return $found[0]
    }

    $forge = @($forgeVersions | ForEach-Object { Select-ExpectedJar "easyhomo-forge-$_-$Version.jar" })
    $fabric = @($fabricVersions | ForEach-Object { Select-ExpectedJar "easyhomo-fabric-$Version+$_.jar" })
    $neoforge = @($neoforgeVersions | ForEach-Object { Select-ExpectedJar "easyhomo-neoforge-$Version+$_.jar" })
}
if ($fabric.Count -ne 41) { throw "Expected 41 Fabric JARs, found $($fabric.Count)" }
if ($neoforge.Count -ne 8) { throw "Expected 8 NeoForge JARs, found $($neoforge.Count)" }
if ($forge.Count -ne 6) { throw "Expected 6 Forge JARs, found $($forge.Count)" }

if (Test-Path -LiteralPath $stage) {
    $resolvedStage = (Resolve-Path -LiteralPath $stage).Path
    if (-not $resolvedStage.StartsWith((Join-Path $repoRoot 'build\release') + [IO.Path]::DirectorySeparatorChar)) {
        throw "Refusing to remove unexpected stage path: $resolvedStage"
    }
    Remove-Item -LiteralPath $resolvedStage -Recurse -Force
}
New-Item -ItemType Directory -Path $stage -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $stage 'mods\fabric') -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $stage 'mods\neoforge') -Force | Out-Null
New-Item -ItemType Directory -Path (Join-Path $stage 'mods\forge') -Force | Out-Null

$manifest = New-Object System.Collections.Generic.List[string]
foreach ($group in @(
    @{ Name = 'fabric'; Jars = $fabric },
    @{ Name = 'neoforge'; Jars = $neoforge },
    @{ Name = 'forge'; Jars = $forge }
)) {
    foreach ($jar in $group.Jars) {
        $target = Join-Path $stage ("mods\{0}\{1}" -f $group.Name, $jar.Name)
        Copy-Item -LiteralPath $jar.FullName -Destination $target -Force
        $hash = (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash.ToLowerInvariant()
        $manifest.Add("$hash  mods/$($group.Name)/$($jar.Name)")
    }
}
$manifest | Set-Content -LiteralPath (Join-Path $stage 'SHA256SUMS.txt') -Encoding ascii
Copy-Item -LiteralPath (Join-Path $repoRoot 'docs\release-notes-0.1.0-mvp.md') -Destination (Join-Path $stage 'RELEASE-NOTES.md') -Force
Copy-Item -LiteralPath (Join-Path $repoRoot 'LICENSE.txt') -Destination (Join-Path $stage 'LICENSE.txt') -Force

if (Test-Path -LiteralPath $zip) { Remove-Item -LiteralPath $zip -Force }
Compress-Archive -LiteralPath $stage -DestinationPath $zip -CompressionLevel Optimal

Write-Output "Staged $($fabric.Count + $neoforge.Count + $forge.Count) JARs"
Write-Output "Directory: $stage"
Write-Output "Archive:   $zip"
Write-Output ("Archive SHA-256: " + (Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash)
