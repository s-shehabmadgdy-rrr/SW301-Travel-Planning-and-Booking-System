# Downloads real, location-specific Unsplash photos for the offline Java Swing UI.
# Run once from repo root: .\scripts\download-photos.ps1
$ErrorActionPreference = 'Stop'
$root = Resolve-Path (Join-Path $PSScriptRoot '..')
$destination = Join-Path $root 'assets\photos'
New-Item -ItemType Directory -Force -Path $destination | Out-Null
$photos = [ordered]@{
    'cairo'      = 'photo-1663351319148-a68a6bc195e6'
    'alexandria' = 'photo-1738512153565-f5160a72d8d8'
    'luxor'      = 'photo-1761560673311-609d646f18a3'
    'aswan'      = 'photo-1655163394362-97de2d3c5c85'
    'dahab'      = 'photo-1775675684146-f10bff1a0014'
    'siwa'       = 'photo-1753488819968-756a12153bae'
}
$failures = 0
foreach ($name in $photos.Keys) {
    $target = Join-Path $destination "$name.jpg"
    if ((Test-Path $target) -and ((Get-Item $target).Length -gt 10000)) {
        Write-Host "Already installed: $name"; continue
    }
    $url = "https://images.unsplash.com/$($photos[$name])?auto=format&fit=crop&w=1200&q=78&fm=jpg"
    try {
        Invoke-WebRequest -Uri $url -OutFile $target -TimeoutSec 35 -MaximumRedirection 5
        if ((Get-Item $target).Length -lt 10000) { throw 'Image download was unexpectedly small.' }
        Write-Host "Downloaded: $name" -ForegroundColor Green
    } catch {
        $failures++
        if (Test-Path $target) { Remove-Item $target -Force }
        Write-Warning "Unable to download $name : $_"
    }
}
if ($failures -eq 0) { Write-Host 'All six destination images are installed. Restart the Java app to see them.' -ForegroundColor Green }
else { Write-Warning "$failures image(s) failed. You can rerun this script. Gradient fallbacks remain available." }
