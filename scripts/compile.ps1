$ErrorActionPreference = 'Stop'
Set-Location (Resolve-Path (Join-Path $PSScriptRoot '..'))
New-Item -ItemType Directory -Force 'build/classes' | Out-Null
$files = @(Get-ChildItem 'src/main/java' -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName)
& javac -encoding UTF-8 -d 'build/classes' $files
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
Write-Host 'Compilation successful.'
