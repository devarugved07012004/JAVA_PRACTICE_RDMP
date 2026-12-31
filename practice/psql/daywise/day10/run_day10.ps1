$folder = Split-Path -Parent $MyInvocation.MyCommand.Path
$sql = Join-Path $folder 'day10.sql'
$output = Join-Path $folder 'day10_output.txt'
$psqlPath = (Get-Command psql -ErrorAction Stop).Source
$command = "`"$psqlPath`" -X -v ON_ERROR_STOP=1 -U postgres -h localhost -p 5432 -d learn_sql -f `"$sql`" > `"$output`" 2>&1"
cmd.exe /d /c $command
$exitCode = $LASTEXITCODE
if ($exitCode -ne 0) { Write-Host "Day 10 failed. See $output" -ForegroundColor Red; exit $exitCode }
Write-Host "Day 10 completed. Output: $output" -ForegroundColor Green
