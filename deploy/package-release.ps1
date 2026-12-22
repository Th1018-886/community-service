# Build the deployment package on Windows.
# Usage (from the project root):
#   powershell -ExecutionPolicy Bypass -File deploy/package-release.ps1
# Output: community-release.tar.gz in the project root.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $root
Write-Host "Project root: $root"

# 1. Backend jar (use the existing target jar when mvn is unavailable)
$mvn = Get-Command mvn -ErrorAction SilentlyContinue
$jar = Get-ChildItem -LiteralPath (Join-Path $root 'target') -Filter '*.jar' -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notlike '*.original' } | Select-Object -First 1
if ($mvn) {
    Write-Host '1/4 Building backend with Maven...'
    & $mvn.Source -q -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw 'Maven build failed' }
} elseif (-not $jar) {
    throw 'mvn was not found and there is no jar in target. Run Maven package in IDEA first.'
} else {
    Write-Host '1/4 mvn not found, using the existing target jar.'
}

# 2. Build both frontends
foreach ($front in @('admin-front', 'h5-front')) {
    $dir = Join-Path $root $front
    if (-not (Test-Path (Join-Path $dir 'node_modules'))) {
        Write-Host "Installing dependencies for $front..."
        Push-Location -LiteralPath $dir
        npm install --no-audit --no-fund
        Pop-Location
    }
    Write-Host "2/4 Building $front..."
    Push-Location -LiteralPath $dir
    npm run build
    if ($LASTEXITCODE -ne 0) { Pop-Location; throw "$front build failed" }
    Pop-Location
}

# 3. Collect files
$release = Join-Path $root 'release'
if (Test-Path -LiteralPath $release) {
    Remove-Item -LiteralPath $release -Recurse -Force
}
New-Item -ItemType Directory -Force -Path (Join-Path $release 'www') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $release 'www/h5') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $release 'sql') | Out-Null

$jar = Get-ChildItem -LiteralPath (Join-Path $root 'target') -Filter '*.jar' |
    Where-Object { $_.Name -notlike '*.original' } | Select-Object -First 1
if (-not $jar) { throw 'Backend jar not found' }
Copy-Item -LiteralPath $jar.FullName -Destination (Join-Path $release 'app.jar')

Write-Host '3/4 Copying admin frontend...'
Copy-Item -Path (Join-Path $root 'admin-front/dist/*') -Destination (Join-Path $release 'www') -Recurse -Force
Write-Host '3/4 Copying H5 frontend...'
Copy-Item -Path (Join-Path $root 'h5-front/dist/*') -Destination (Join-Path $release 'www/h5') -Recurse -Force
Copy-Item -LiteralPath (Join-Path $root 'sql/init.sql') -Destination (Join-Path $release 'sql/init.sql')
Copy-Item -LiteralPath (Join-Path $root 'deploy/nginx-community.conf') -Destination (Join-Path $release 'nginx-community.conf')
Copy-Item -LiteralPath (Join-Path $root 'deploy/community.service') -Destination (Join-Path $release 'community.service')

# 4. Create tar.gz
$tar = Join-Path $root 'community-release.tar.gz'
if (Test-Path -LiteralPath $tar) { Remove-Item -LiteralPath $tar -Force }
Write-Host '4/4 Creating community-release.tar.gz...'
tar -czf $tar -C $release .
Write-Host "Done: $tar"
Write-Host "Upload with: scp community-release.tar.gz root@SERVER_IP:/tmp/"
