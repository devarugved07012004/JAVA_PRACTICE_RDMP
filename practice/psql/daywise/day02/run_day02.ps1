$ErrorActionPreference = 'Continue'

$folder = Split-Path -Parent $MyInvocation.MyCommand.Path

$sql = Join-Path $folder 'day02.sql'
$output = Join-Path $folder 'day02_output.txt'

if (-not (Get-Command psql -ErrorAction SilentlyContinue)) {
    throw 'psql not found in PATH.'
}

# Run PostgreSQL through cmd.exe so that notices do not
# interrupt execution under Windows PowerShell 5.1.

$psqlPath = (Get-Command psql).Source

$command = "`"$psqlPath`" -X -v ON_ERROR_STOP=1 -U postgres -h localhost -p 5432 -d learn_sql -f `"$sql`" > `"$output`" 2>&1"

cmd.exe /d /c $command

$exitCode = $LASTEXITCODE

if ($exitCode -ne 0) {
    Write-Host "Day 2 failed. Check: $output" -ForegroundColor Red
    exit $exitCode
}

Write-Host "Day 2 completed successfully!" -ForegroundColor Green
Write-Host "Output saved to: $output"