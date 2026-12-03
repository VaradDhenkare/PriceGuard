$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

function New-Base64Secret([int]$ByteCount) {
    $bytes = New-Object byte[] $ByteCount
    $generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try {
        $generator.GetBytes($bytes)
    } finally {
        $generator.Dispose()
    }
    return [Convert]::ToBase64String($bytes)
}

function Initialize-LocalEnvironment {
    $envFile = Join-Path $PSScriptRoot '.env'
    $values = @{}

    if (Test-Path $envFile) {
        foreach ($line in Get-Content $envFile) {
            if ($line -match '^\s*([A-Za-z_][A-Za-z0-9_]*)=(.*)$' -and -not $line.TrimStart().StartsWith('#')) {
                $values[$matches[1]] = $matches[2]
            }
        }
    }

    if ([string]::IsNullOrWhiteSpace($values['DB_PASSWORD'])) {
        $values['DB_PASSWORD'] = New-Base64Secret 24
    }
    if ([string]::IsNullOrWhiteSpace($values['APP_JWT_SECRET'])) {
        $values['APP_JWT_SECRET'] = New-Base64Secret 32
    }

    @(
        "DB_PASSWORD=$($values['DB_PASSWORD'])"
        "APP_JWT_SECRET=$($values['APP_JWT_SECRET'])"
    ) | Set-Content -Path $envFile -Encoding ASCII

    $env:DB_PASSWORD = $values['DB_PASSWORD']
    $env:APP_JWT_SECRET = $values['APP_JWT_SECRET']
}

function Find-Jdk21 {
    $roots = @(
        $env:JAVA_HOME,
        'C:\Program Files\Java',
        'C:\Program Files\Eclipse Adoptium',
        "$env:LOCALAPPDATA\Programs\Eclipse Adoptium"
    ) | Where-Object { $_ -and (Test-Path $_) }

    $candidates = foreach ($root in $roots) {
        if (Test-Path (Join-Path $root 'bin\java.exe')) {
            $root
        } else {
            Get-ChildItem -Path $root -Directory -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -match 'jdk.*21|21.*jdk' } |
                Select-Object -ExpandProperty FullName
        }
    }

    foreach ($candidate in ($candidates | Select-Object -Unique)) {
        $java = Join-Path $candidate 'bin\java.exe'
        if (Test-Path $java) {
            $version = (& $java -version 2>&1 | Out-String)
            if ($version -match 'version "21(?:\.|")') {
                return $candidate
            }
        }
    }

    return $null
}

$jdkHome = Find-Jdk21
if (-not $jdkHome) {
    if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
        throw 'JDK 21 was not found and winget is unavailable. Install Eclipse Temurin JDK 21, then rerun this script.'
    }

    winget install --id EclipseAdoptium.Temurin.21.JDK --exact --silent --accept-package-agreements --accept-source-agreements
    if ($LASTEXITCODE -ne 0) {
        throw "JDK 21 installation failed (winget exit code $LASTEXITCODE)."
    }

    $jdkHome = Find-Jdk21
    if (-not $jdkHome) {
        throw 'JDK 21 installation completed, but its location could not be found. Open a new terminal and rerun this script.'
    }
}

$env:JAVA_HOME = $jdkHome
$env:PATH = "$jdkHome\bin;$env:PATH"
Write-Host "Using JDK: $jdkHome"

Initialize-LocalEnvironment
Write-Host 'Local database and JWT settings are ready (.env is excluded from Git).'

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    throw 'Docker Desktop is required. Install and start Docker Desktop, then rerun this script.'
}

docker info *> $null
if ($LASTEXITCODE -ne 0) {
    throw 'Docker is installed but its engine is not running. Start Docker Desktop, then rerun this script.'
}

docker compose up -d --wait db
if ($LASTEXITCODE -ne 0) {
    throw 'Could not start the PostgreSQL service. Check Docker Compose output and try again.'
}

& "$PSScriptRoot\mvnw.cmd" spring-boot:run
exit $LASTEXITCODE
