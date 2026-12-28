$ErrorActionPreference = 'Continue'

$folder = Split-Path -Parent $MyInvocation.MyCommand.Path

$sql = Join-Path $folder 'day01.sql'
$output = Join-Path $folder 'day01_output.txt'

if (-not (Get-Command psql -ErrorAction SilentlyContinue)) {
    throw 'psql not found in PATH.'
}

# Capture PostgreSQL stdout and stderr in one output file.
# Using cmd.exe avoids PowerShell 5.1 converting PostgreSQL
# informational stderr messages into terminating errors.

$psqlPath = (Get-Command psql).Source

$command = "`"$psqlPath`" -X -v ON_ERROR_STOP=1 -U postgres -h localhost -p 5432 -d learn_sql -f `"$sql`" > `"$output`" 2>&1"

cmd.exe /d /c $command

$exitCode = $LASTEXITCODE

if ($exitCode -ne 0) {
    Write-Host "Day 1 failed. Check: $output" -ForegroundColor Red
    exit $exitCode
}

Write-Host "Day 1 completed successfully!" -ForegroundColor Green
Write-Host "Output saved to: $output"