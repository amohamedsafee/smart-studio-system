# Daily MySQL Backup Script (Windows PowerShell)
param(
    [string]$ContainerName = "smart-studio-system-mysql-1",
    [string]$Database = "smart_studio",
    [string]$BackupDir = "D:\Backups\smart-studio"
)

New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$outFile = Join-Path $BackupDir "${Database}_${timestamp}.sql"

docker exec $ContainerName mysqldump -u root -p"$env:DB_PASSWORD" $Database > $outFile
Write-Host "Backup created: $outFile"
# Restore command:
# Get-Content $outFile | docker exec -i $ContainerName mysql -u root -p"$env:DB_PASSWORD" $Database
