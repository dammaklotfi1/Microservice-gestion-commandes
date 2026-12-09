# Démarre les 5 microservices, chacun dans sa propre fenêtre PowerShell, dans le bon ordre.
# Prérequis : MongoDB et MySQL démarrés (docker compose up -d), JDK 17+ installé.
$racine = $PSScriptRoot

function Wait-Url($url, $nom) {
    Write-Host "Attente de $nom ($url)..." -NoNewline
    for ($i = 0; $i -lt 90; $i++) {
        try { Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 2 | Out-Null; Write-Host " OK"; return } catch { Start-Sleep -Seconds 2 }
    }
    Write-Host " délai dépassé, vérifiez la fenêtre de $nom"
}

function Start-Service-Fenetre($nom) {
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='$nom'; Set-Location '$racine\$nom'; ..\mvnw.cmd spring-boot:run"
}

Start-Service-Fenetre "config-service"
Wait-Url "http://localhost:8888/application/default" "config-service"

Start-Service-Fenetre "discovery-service"
Wait-Url "http://localhost:8761" "discovery-service"

Start-Service-Fenetre "produit-service"
Start-Service-Fenetre "commande-service"
Wait-Url "http://localhost:8081/actuator/health" "produit-service"
Wait-Url "http://localhost:8082/actuator/health" "commande-service"

Start-Service-Fenetre "proxy-service"
Wait-Url "http://localhost:8083/actuator/health" "proxy-service"

Write-Host ""
Write-Host "Tout est démarré. Attendez ~30 s que la Gateway récupère le registre Eureka, puis :"
Write-Host "  Eureka  : http://localhost:8761"
Write-Host "  Swagger : http://localhost:8083/swagger-ui.html"
