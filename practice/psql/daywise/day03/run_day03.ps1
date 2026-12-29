# ==========================================
# DAY 03 - SQL EXECUTION SCRIPT
# ==========================================

$ErrorActionPreference = 'Continue'

# Get current script directory
$folder = Split-Path -Parent $MyInvocation.MyCommand.Path

# SQL file location
$sql = Join-Path $folder 'day03.sql'

# Output file location
$output = Join-Path $folder 'day03_output.txt'

# Check PostgreSQL availability
if (-not (Get-Command psql -ErrorAction SilentlyContinue)) {
    throw 'psql not found in PATH.'
}

# Get psql executable path
$psqlPath = (Get-Command psql).Source

# Build PostgreSQL execution command
$command = "`"$psqlPath`" -X -v ON_ERROR_STOP=1 -U postgres -h localhost -p 5432 -d learn_sql -f `"$sql`" > `"$output`" 2>&1"

# Execute SQL and capture output
cmd.exe /d /c $command

# Capture PostgreSQL exit code
$exitCode = $LASTEXITCODE

# Check execution status
if ($exitCode -ne 0) {
    Write-Host "Day 3 execution failed!" -ForegroundColor Red
    Write-Host "Check output: $output"
    exit $exitCode
}

# Success message
Write-Host "Day 3 completed successfully!" -ForegroundColor Green
Write-Host "Output saved to: $output"