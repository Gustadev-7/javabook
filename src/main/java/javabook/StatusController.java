package javabook;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Rota mais simples do sistema: serve só para conferir se a aplicação está no ar.
@RestController
public class StatusController {

    // GET /status — responde {"status": "ok"}. Público, sem token.
    // Map.of cria um mapa com um par chave-valor; o Spring o converte em JSON.
    @GetMapping("/status")
    public Map<String, String> consultarStatus() {
        return Map.of("status", "ok");
    }
}