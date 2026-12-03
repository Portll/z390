# GetCheckStyle.PS1: install or verify the Checkstyle -all.jar pinned in src/checkstyle.xml
# The jar must match the SHA-256 pinned in src/checkstyle.xml; a mismatch is an error
param(
    [switch]$VerifyOnly
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

Set-Location -LiteralPath (Join-Path $PSScriptRoot '..')

$configFile   = 'src\checkstyle.xml'
$metaName     = 'org.z390.checkstyle.version'
$shaName      = 'org.z390.checkstyle.sha256'
$outDir       = 'build\checkstyle'
$outFile      = Join-Path $outDir 'checkstyle-all.jar'
$versionFile  = Join-Path $outDir 'version.txt'

# The metadata element MUST be a single line; see comment in src/checkstyle.xml
$pattern = '^\s*<metadata name="' + [regex]::Escape($metaName) + '" value="([^"]+)"\s*/>\s*$'
$matches = @(Select-String -Path $configFile -Pattern $pattern)
if ($matches.Count -eq 0) {
    Write-Host "GetCheckStyle: pinned version not found in $configFile" -ForegroundColor Red
    Write-Host "Expected one line: <metadata name=`"$metaName`" value=`"checkstyle-X.Y.Z`"/>"
    exit 1
}
if ($matches.Count -gt 1) {
    Write-Host "GetCheckStyle: multiple $metaName metadata lines in $configFile" -ForegroundColor Red
    exit 1
}
$tag = $matches[0].Matches[0].Groups[1].Value

$shaPattern = '^\s*<metadata name="' + [regex]::Escape($shaName) + '" value="([0-9a-f]{64})"\s*/>\s*$'
$shaMatches = @(Select-String -Path $configFile -Pattern $shaPattern -CaseSensitive)
if ($shaMatches.Count -eq 0) {
    Write-Host "GetCheckStyle: pinned SHA-256 not found in $configFile" -ForegroundColor Red
    Write-Host "Expected one line: <metadata name=`"$shaName`" value=`"<64 lowercase hex digits>`"/>"
    exit 1
}
if ($shaMatches.Count -gt 1) {
    Write-Host "GetCheckStyle: multiple $shaName metadata lines in $configFile" -ForegroundColor Red
    exit 1
}
$wantSha = $shaMatches[0].Matches[0].Groups[1].Value

# Find a SHA-256 tool before doing anything that needs one
if (-not (Get-Command Get-FileHash -ErrorAction SilentlyContinue)) {
    Write-Host "GetCheckStyle: Get-FileHash (PowerShell 4 or later) is needed to check the jar" -ForegroundColor Red
    exit 1
}

# Get-Sha256: return the SHA-256 of a file as lowercase hex
function Get-Sha256([string]$path) {
    return (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant()
}

$have = ''
if (Test-Path -LiteralPath $versionFile) {
    $have = (Get-Content -LiteralPath $versionFile -Raw).Trim()
}

if ($VerifyOnly) {
    if (-not (Test-Path -LiteralPath $outFile)) {
        Write-Host "GetCheckStyle: $outFile is missing - run with *All" -ForegroundColor Red
        exit 1
    }
    if ($have -ne $tag) {
        Write-Host "GetCheckStyle: installed '$have' does not match pin '$tag' - run with *All" -ForegroundColor Red
        exit 1
    }
    $gotSha = Get-Sha256 $outFile
    if ($gotSha -ne $wantSha) {
        Write-Host "GetCheckStyle: $outFile SHA-256 $gotSha does not match pin $wantSha - run with *All" -ForegroundColor Red
        exit 1
    }
    Write-Host "Checkstyle $tag OK"
    exit 0
}

New-Item -ItemType Directory -Force -Path $outDir | Out-Null

if ((Test-Path -LiteralPath $outFile) -and ($have -eq $tag)) {
    if ((Get-Sha256 $outFile) -eq $wantSha) {
        Write-Host "Checkstyle $tag already present"
        exit 0
    }
    Write-Host "Installed $outFile does not match the pinned SHA-256; downloading again"
}

$uri     = "https://github.com/checkstyle/checkstyle/releases/download/$tag/$tag-all.jar"
$tmpFile = "$outFile.tmp"

Write-Host "Downloading linter $tag from checkstyle repository on github.com..."
Write-Progress -Activity "Download" -Status $uri -PercentComplete 0
try {
    Invoke-WebRequest -Uri $uri -OutFile $tmpFile -UseBasicParsing
    $gotSha = Get-Sha256 $tmpFile
    if ($gotSha -ne $wantSha) {
        throw "downloaded $tag-all.jar SHA-256 $gotSha does not match pin $wantSha"
    }
    Move-Item -LiteralPath $tmpFile -Destination $outFile -Force
    Set-Content -LiteralPath $versionFile -Value $tag
    Write-Progress -Activity "Download" -Completed
    Write-Host "Download finished: $tag"
    exit 0
}
catch {
    Write-Progress -Activity "Download" -Completed
    if (Test-Path -LiteralPath $tmpFile) { Remove-Item -LiteralPath $tmpFile -Force }
    Write-Host "Download failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
