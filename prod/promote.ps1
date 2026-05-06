# Configurações
$PRODUCTION_HOST = "67.207.68.56"
$STAGING_HOST = "161.35.170.14"
$REMOTE_USER = "root"
$REMOTE_PATH = "/opt/erp/stack/erp-api-0.0.1-SNAPSHOT.jar"
$LOCAL_PATH = "../target/erp-api-STAGING.jar"

# Gerando timestamp
$TIMESTAMP = (Get-Date -Format "yyyy_MM_dd_HH_mm_ss")
$DESTINATION_PATH = "/opt/erp/stack/erp-api_$TIMESTAMP.jar"

# Copiando arquivo do servidor STAGING para local
Write-Host "Copiando aplicativo do servidor STAGING para o local..."
scp "$REMOTE_USER@$STAGING_HOST:`"$REMOTE_PATH`"" "$LOCAL_PATH"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Arquivo .jar salvo com sucesso no local."

    # Salvando o arquivo .jar de produção
    Write-Host "Salvando backup do arquivo .jar existente em produção..."
    ssh "$REMOTE_USER@$PRODUCTION_HOST" "cp $REMOTE_PATH $DESTINATION_PATH"

    if ($LASTEXITCODE -eq 0) {
        Write-Host "Backup criado com sucesso no servidor de produção."

        # Copiando arquivo do local para o servidor PRODUCTION
        Write-Host "Copiando aplicativo do local para o servidor PRODUCTION..."
        scp "$LOCAL_PATH" "$REMOTE_USER@$PRODUCTION_HOST:`"$REMOTE_PATH`""

        if ($LASTEXITCODE -eq 0) {
            Write-Host "Arquivo .jar atualizado com sucesso no servidor de PRODUÇÃO."
        } else {
            Write-Host "Falha ao copiar o novo arquivo para o servidor de PRODUÇÃO. Verifique o arquivo local e as permissões no servidor."
        }
    } else {
        Write-Host "Falha ao criar o backup do arquivo em produção. Verifique as permissões no servidor de PRODUÇÃO."
    }
} else {
    Write-Host "Falha ao copiar o arquivo do servidor de STAGING para o local. Verifique a conexão ou o caminho remoto."
}