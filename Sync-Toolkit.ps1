#Requires -Version 7.2
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Consumer,
    [string]$Revision,
    [switch]$Check
)
$ErrorActionPreference = 'Stop'
$destination = Join-Path (Resolve-Path -LiteralPath $Consumer).Path 'gradle/toolkit'
$pinPath = Join-Path $destination 'toolkit.properties'
$pin = ConvertFrom-StringData (Get-Content -LiteralPath $pinPath -Raw -Encoding utf8)
if ($pin.namespace -cnotmatch '^net\.j40climb\.[a-z][a-z0-9_]*\.internal\.toolkit$' -or
    $pin.modules -cnotmatch '^[a-z][a-z0-9_]*(,[a-z][a-z0-9_]*)*$') {
    throw "Expected a private namespace and comma-separated modules in $pinPath"
}

function Read-ToolkitGit {
    $lines = git -C $PSScriptRoot @args
    if ($LASTEXITCODE) { throw "Toolkit git command failed: $args" }
    $lines
}

# Read the commit, even if the local checkout has uncommitted changes.
if (!$Revision) { $Revision = if ($Check) { $pin.revision } else { 'HEAD' } }
$commit = Read-ToolkitGit rev-parse --verify --end-of-options "$Revision^{commit}"
$expected = [Collections.Generic.Dictionary[string,string]]::new([StringComparer]::Ordinal)
$expected['embed.gradle'] = ((Read-ToolkitGit show "${commit}:gradle/embed.gradle") -join "`n") + "`n"
foreach ($module in $pin.modules.Split(',')) {
    $root = "modules/$module/src/main/java/net/j40climb/toolkit/"
    $paths = @(Read-ToolkitGit ls-tree -r --name-only $commit -- "$root$module/" | Where-Object { $_ -clike '*.java' })
    if (!$paths.Count) { throw "No Java sources for module '$module' at $commit" }
    foreach ($path in $paths) {
        $relative = $path.Substring($root.Length)
        if ($relative -cnotmatch '^([a-zA-Z0-9_]+/)+[a-zA-Z0-9_-]+\.java$') { throw "Unsupported path: $path" }
        $expected.Add("sources/$relative", ((Read-ToolkitGit show "${commit}:$path") -join "`n") + "`n")
    }
}

# Match the UTF-8 digest in gradle/embed.gradle on Windows and Linux.
$sourcePaths = [string[]]@($expected.Keys | Where-Object { $_.StartsWith('sources/') })
[Array]::Sort($sourcePaths, [StringComparer]::Ordinal)
$content = foreach ($path in $sourcePaths) { $path.Substring('sources/'.Length) + "`n" + $expected[$path] }
$hash = [Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes($content -join ''))
$expected['toolkit.properties'] = @(
    "namespace=$($pin.namespace)"
    "modules=$($pin.modules)"
    "revision=$commit"
    "sha256=$([Convert]::ToHexString($hash).ToLowerInvariant())"
    ''
) -join "`n"

$changed = @()
foreach ($entry in $expected.GetEnumerator()) {
    $file = Join-Path $destination $entry.Key
    if ([IO.File]::Exists($file) -and [IO.File]::ReadAllText($file).Replace("`r`n", "`n") -ceq $entry.Value) { continue }
    $changed += $entry.Key
    if (!$Check) {
        [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($file))
        [IO.File]::WriteAllText($file, $entry.Value)
    }
}
# Only the generated sources directory is managed. Prune classes dropped by an upgrade.
$sourceDir = Join-Path $destination 'sources'
if (Test-Path -LiteralPath $sourceDir) {
    foreach ($file in Get-ChildItem -LiteralPath $sourceDir -Recurse -File -Force) {
        $relative = [IO.Path]::GetRelativePath($destination, $file.FullName).Replace('\','/')
        if ($expected.ContainsKey($relative)) { continue }
        $changed += $relative
        if (!$Check) {
            if ($file.Extension -cne '.java') { throw "Unexpected file in generated toolkit sources: $relative" }
            Remove-Item -LiteralPath $file.FullName
        }
    }
}
if ($Check -and $changed.Count) { throw "Toolkit differs from $commit in $destination ($($changed -join ', '))" }
Write-Output "Toolkit $commit ($($pin.modules)) at $destination, $($changed.Count) changes"
