$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$base = (Get-Location).Path
$work = Join-Path $base 'build'
$classes = Join-Path $work 'classes'
if (Test-Path $classes) { Remove-Item -LiteralPath $classes -Recurse -Force }
New-Item -ItemType Directory -Path $classes -Force | Out-Null
$paths = @(Get-ChildItem -LiteralPath (Join-Path $base 'src') -Recurse -Filter '*.java' | ForEach-Object { '"' + $_.FullName.Substring($base.Length+1).Replace('\','/') + '"' })
if (!$paths.Count) { throw 'No Java source files found' }
[IO.File]::WriteAllLines((Join-Path $work 'sources.txt'), [string[]]$paths, (New-Object Text.UTF8Encoding($false)))
& javac --release 21 -encoding UTF-8 -d 'build/classes' '@build/sources.txt'
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed; old JAR not replaced.' }
& jar --create --file 'build/UniScheduleWeb.jar' --main-class unischedule.web.WebApp -C 'build/classes' .
if ($LASTEXITCODE -ne 0) { throw 'JAR creation failed.' }
Copy-Item -LiteralPath 'build/UniScheduleWeb.jar' -Destination 'UniScheduleWeb.jar' -Force
Write-Host 'V7 build successful.'
