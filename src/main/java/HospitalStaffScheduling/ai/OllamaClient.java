// [AI] legatura cu modelul AI local (Ollama)
package HospitalStaffScheduling.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Singura clasa care "vorbeste" cu modelul AI (Ollama, care ruleaza local pe portul 11434).
// Daca vrem alt model sau alt furnizor, schimbam doar aici si in application.properties.
@Component
public class OllamaClient {

    private final RestClient restClient;
    private final String model;

    public OllamaClient(@Value("${ollama.url}") String ollamaUrl, @Value("${ollama.model}") String model) {
        // Modelul poate raspunde in cateva zeci de secunde la prima cerere (se incarca pe placa video)
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(120));

        this.restClient = RestClient.builder()
                .baseUrl(ollamaUrl)
                .requestFactory(requestFactory)
                .build();
        this.model = model;
    }

    // Trimite instructiunile (systemPrompt) si mesajul, intoarce textul raspunsului.
    // jsonSchema: daca nu e null, Ollama e OBLIGAT sa raspunda cu JSON de forma asta.
    public String chat(String systemPrompt, String userMessage, Map<String, Object> jsonSchema) {
        Map<String, Object> request = new HashMap<>();
        request.put("model", model);
        request.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)));
        request.put("stream", false);              // raspunsul vine tot odata, nu bucata cu bucata
        request.put("think", false);               // fara "Thinking...": raspuns mult mai rapid
        request.put("options", Map.of("temperature", 0)); // acelasi raspuns la aceeasi intrebare
        if (jsonSchema != null) {
            request.put("format", jsonSchema);
        }

        try {
            Map<?, ?> response = restClient.post()
                    .uri("/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(Map.class);

            // Raspunsul Ollama arata asa: { "message": { "role": "assistant", "content": "..." }, ... }
            Map<?, ?> message = (Map<?, ?>) response.get("message");
            return (String) message.get("content");
        } catch (RestClientException e) {
            // Ollama oprit sau model nedescarcat: restul aplicatiei merge in continuare
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI is not available. Is Ollama running and is the model '" + model + "' downloaded?");
        }
    }
}
