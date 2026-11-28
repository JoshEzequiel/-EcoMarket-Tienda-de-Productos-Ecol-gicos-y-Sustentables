if (-not $env:MONGODB_URI) {
    $env:MONGODB_URI = Read-Host "Pega la cadena de conexion de MongoDB Atlas"
}

if ([string]::IsNullOrWhiteSpace($env:MONGODB_URI)) {
    Write-Host "Falta la cadena de conexion de MongoDB."
    exit 1
}

.\mvnw.cmd spring-boot:run
