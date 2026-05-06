package uk.co.metaenterprices.api.presentation.rest;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/metabase")
public class MetabaseEmbedController {

    @Value("${metabase.site-url}")
    private String metabaseSiteUrl;

    @Value("${metabase.secret-key}")
    private String metabaseSecretKey;

    @Value("${metabase.embed.default-expiration-minutes}")
    private Integer defaultExpirationMinutes;

    static final Logger log = LoggerFactory.getLogger(MetabaseEmbedController.class);

    /**
     * Endpoint para gerar URL de incorporação do dashboard do Metabase
     *
     * @param dashboardId ID do dashboard a ser incluído
     * @return URL do iframe gerado
     */
    @GetMapping("/embed")
    public Map<String, String> generateEmbedLink(
            @RequestParam("dashboardId") Integer dashboardId) {
        log.info("Iniciando processo para gerar URL de incorporação.");
        log.info("Dashboard ID: {}", dashboardId);
        log.info("Metabase Site URL: {}", metabaseSiteUrl);
        log.info("Metabase Secret Key: {}", metabaseSecretKey);

        // Validações: dashboardId obrigatório
        if (dashboardId == null) {
            log.error("Erro: O ID do dashboard (dashboardId) não foi fornecido.");
            throw new IllegalArgumentException("O ID do dashboard (dashboardId) é obrigatório.");
        }

        try {
            // Criar o payload do token
            Map<String, Object> resource = new HashMap<>();
            resource.put("dashboard", dashboardId);
            
            Map<String, Object> params = new HashMap<>();
            
            // Calcular expiração em segundos (Unix timestamp)
            long expirationTime = System.currentTimeMillis() / 1000 + (defaultExpirationMinutes * 60);
            
            // Criar o token JWT com o formato correto do Metabase
            Algorithm algorithm = Algorithm.HMAC256(metabaseSecretKey);
            String token = JWT.create()
                    .withClaim("resource", resource)
                    .withClaim("params", params)
                    .withClaim("exp", expirationTime)
                    .sign(algorithm);
            
            log.info("Token gerado: {}", token);
            
            // Construção da URL de incorporação do iframe com o token
            String iframeUrl = metabaseSiteUrl + "/embed/dashboard/" + token + 
                             "#bordered=true&titled=true";
            
            log.info("URL de incorporação gerado: {}", iframeUrl);

            // Resposta com a URL gerada
            Map<String, String> response = new HashMap<>();
            response.put("iframeUrl", iframeUrl);

            return response;

        } catch (Exception e) {
            log.error("Erro ao gerar URL de incorporação: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao gerar URL de incorporação: " + e.getMessage(), e);
        }
    }
}