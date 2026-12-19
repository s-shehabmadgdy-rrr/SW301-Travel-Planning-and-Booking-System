# Run from repository root after extracting the patch into your Git clone.
$ErrorActionPreference = 'Stop'
if (-not (Test-Path '.git')) { throw 'Open your cloned Git repository folder first.' }

# Move only existing team documentation. Git history is preserved via git mv.
$moves = @(
  @('docs/uml/SequenceDiagrams.md', 'docs/phase-2/uml/sequence/Maya_SequenceDiagrams.md'),
  @('docs/uml/loginsd.png', 'docs/phase-2/uml/sequence/login.png'),
  @('docs/uml/registersd.png', 'docs/phase-2/uml/sequence/registration.png'),
  @('docs/uml/searchsd.png', 'docs/phase-2/uml/sequence/search.png'),
  @('Documentation/Hotel-Booking-Sequence-Diagram.md', 'docs/phase-2/uml/sequence/Abdel_HotelBooking.md'),
  @('Documentation/Cancel-Booking-Sequence-Diagram.md', 'docs/phase-2/uml/sequence/Abdel_CancelBooking.md'),
  @('Documentation/Booking-State-Diagram.md', 'docs/phase-2/uml/state/Abdel_BookingState.md')
)
foreach ($pair in $moves) {
  $from = $pair[0]; $to = $pair[1]
  if (Test-Path $from) {
    New-Item -ItemType Directory -Force (Split-Path $to) | Out-Null
    if (Test-Path $to) { Write-Host "Keeping existing $to; source $from still exists"; continue }
    git mv -- $from $to
    if ($LASTEXITCODE -ne 0) { throw "Could not move $from" }
  }
}
# The refined class file was already copied into its new directory by this patch.
$oldClass = 'docs/phase-2/REFINED_CLASS_DIAGRAM.puml'
$newClass = 'docs/phase-2/uml/class/RefinedClassDiagram.puml'
if ((Test-Path $oldClass) -and (Test-Path $newClass)) {
    $a = (Get-FileHash $oldClass -Algorithm SHA256).Hash
    $b = (Get-FileHash $newClass -Algorithm SHA256).Hash
    if ($a -eq $b) { git rm -- $oldClass; if ($LASTEXITCODE -ne 0) { throw 'Could not remove duplicate class diagram' } }
    else { Write-Host 'Old class diagram differs; keeping both for review.' }
}
Write-Host 'Documentation files organized without rewriting content.' 
Write-Host 'Run .\scripts\compile.ps1 and .\scripts\test.ps1, then git status.'

