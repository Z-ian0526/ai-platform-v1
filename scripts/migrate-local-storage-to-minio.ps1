param(
    [string]$LocalPath = (Join-Path $PSScriptRoot "..\upload\mining"),
    [string]$Endpoint = "http://host.docker.internal:9000",
    [string]$Bucket = "mining-platform",
    [string]$AccessKey = "minioadmin",
    [string]$SecretKey = "minioadmin123",
    [string]$DockerHost = "npipe:////./pipe/dockerDesktopLinuxEngine"
)

$ErrorActionPreference = "Stop"

$resolvedLocalPath = (Resolve-Path -LiteralPath $LocalPath).Path
$dockerConfig = Join-Path $env:TEMP "codex-docker-config"
New-Item -ItemType Directory -Force -Path $dockerConfig | Out-Null
$previousDockerConfig = $env:DOCKER_CONFIG
$env:DOCKER_CONFIG = $dockerConfig

Write-Host "Local storage path: $resolvedLocalPath"
Write-Host "MinIO endpoint from migration container: $Endpoint"
Write-Host "Target bucket: $Bucket"
Write-Host "Docker host: $DockerHost"

$stats = Get-ChildItem -LiteralPath $resolvedLocalPath -Recurse -File | Measure-Object -Property Length -Sum
Write-Host "Local files: $($stats.Count)"
Write-Host "Local bytes: $($stats.Sum)"

try {
    & docker -H $DockerHost run --rm `
      --entrypoint /bin/sh `
      -v "${resolvedLocalPath}:/source:ro" `
      minio/mc `
      -c "mc alias set target '$Endpoint' '$AccessKey' '$SecretKey' && mc mb --ignore-existing target/$Bucket && mc mirror --overwrite /source target/$Bucket"

    if ($LASTEXITCODE -ne 0) {
        throw "Migration failed with exit code $LASTEXITCODE"
    }

    Write-Host "Migration finished. Verifying remote summary..."

    & docker -H $DockerHost run --rm `
      --entrypoint /bin/sh `
      minio/mc `
      -c "mc alias set target '$Endpoint' '$AccessKey' '$SecretKey' >/dev/null && mc ls --recursive --summarize target/$Bucket"

    if ($LASTEXITCODE -ne 0) {
        throw "Verification failed with exit code $LASTEXITCODE"
    }
}
finally {
    $env:DOCKER_CONFIG = $previousDockerConfig
}
