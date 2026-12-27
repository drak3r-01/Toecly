# Run by CI: starts the packaged program with the data of the former Flutter app, takes a picture,
# closes it, and checks that it stopped by itself and kept the data.
$ErrorActionPreference = "Stop"
$app = "desktopApp/build/compose/binaries/main-release/app/toecly"
$folder = Join-Path $env:APPDATA "Toecly\Toecly"
New-Item -ItemType Directory -Force $folder | Out-Null
$saved = '{"flutter.language":"fr","flutter.answer_stats":"{\"version\":1,\"data\":{\"part5\":[180,148],\"part6\":[90,64],\"part7\":[140,90]}}"}'
[IO.File]::WriteAllText("$folder\shared_preferences.json", $saved)

"{0:N0} MB on disk" -f ((Get-ChildItem $app -Recurse -File | Measure-Object Length -Sum).Sum / 1MB)
$watch = [Diagnostics.Stopwatch]::StartNew()
Start-Process "$app/toecly.exe"
$window = $null
while (-not $window) {
  if ($watch.Elapsed.TotalSeconds -gt 60) { throw "No window after 60 seconds" }
  Start-Sleep -Milliseconds 100
  $window = Get-Process toecly -ErrorAction SilentlyContinue | Where-Object MainWindowTitle -eq "Toecly"
}
"Window after {0:N1} s" -f $watch.Elapsed.TotalSeconds
Start-Sleep 8

Add-Type -AssemblyName System.Windows.Forms, System.Drawing
$screen = [Windows.Forms.Screen]::PrimaryScreen.Bounds
$picture = New-Object Drawing.Bitmap $screen.Width, $screen.Height
[Drawing.Graphics]::FromImage($picture).CopyFromScreen($screen.Location, [Drawing.Point]::Empty, $screen.Size)
$picture.Save("$PWD/windows-home.png")

$window.Refresh()
$before = $window.TotalProcessorTime
Start-Sleep 10
$window.Refresh()
"{0:N0} MB of memory, {1:N0} ms of processor in 10 idle seconds" -f ($window.WorkingSet64 / 1MB), ($window.TotalProcessorTime - $before).TotalMilliseconds

[void]$window.CloseMainWindow()
if (-not $window.WaitForExit(15000)) { throw "The program does not close" }
if (-not (Get-Content "$folder\shared_preferences.json" -Raw).Contains("[180,148]")) { throw "The saved progress was lost" }
