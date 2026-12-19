$ErrorActionPreference = 'Stop'
Set-Location (Resolve-Path (Join-Path $PSScriptRoot '..'))
New-Item -ItemType Directory -Force 'build/classes' | Out-Null
$files = @(Get-ChildItem 'src/main/java','src/test/java' -Recurse -Filter '*.java' | Select-Object -ExpandProperty FullName)
& javac -encoding UTF-8 -d 'build/classes' $files
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
& java -cp 'build/classes' com.team118.travel.SmokeTest
if ($LASTEXITCODE -ne 0) { throw 'Tests failed.' }

& java -cp 'build/classes' com.team118.travel.DemoSeedSmokeTest
if ($LASTEXITCODE -ne 0) { throw 'Demo data tests failed.' }
