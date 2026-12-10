$ErrorActionPreference = 'Stop'
Set-Location (Resolve-Path (Join-Path $PSScriptRoot '..'))
if (-not (Get-Command javac -ErrorAction SilentlyContinue)) { throw 'Install JDK 17+ and add javac to PATH.' }
New-Item -ItemType Directory -Force 'build/classes' | Out-Null
$files = @(Get-ChildItem 'src/main/java' -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName)
if ($files.Count -eq 0) { throw 'No Java files found.' }
& javac -encoding UTF-8 -d 'build/classes' $files
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
& java -cp 'build/classes' com.team118.travel.App
