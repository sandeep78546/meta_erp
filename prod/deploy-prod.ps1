# Defina as variáveis remotas
$REMOTE_HOST = "67.207.68.56"
$REMOTE_USER = "root"
$PRIVATE_KEY_PATH = "$HOME\.ssh\id_rsa-meta"

# Mensagem inicial
Write-Host "Deploying application..."

# Tente executar a conexão SSH e capturar possíveis falhas
try {
    & ssh -i $PRIVATE_KEY_PATH "$REMOTE_USER@$REMOTE_HOST" "./deploy.sh"

    # Verificação do código de saída
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Application deployed successfully."
    } else {
        Write-Host "Failed to deploy application. Exit code: $LASTEXITCODE"
    }
} catch {
    # Tratamento de exceções no caso de falha do SSH
    Write-Host "An error occurred during deployment:"
    Write-Host $_.Exception.Message
}