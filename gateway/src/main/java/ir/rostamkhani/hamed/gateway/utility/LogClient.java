package ir.rostamkhani.hamed.gateway.utility;

import ir.rostamkhani.hamed.gateway.model.SecurityLog;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.ObjectMapper;

public class LogClient {
    private static final WebClient client = WebClient.create("http://localhost:8090");
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void sendLog(SecurityLog log) {
        // non-blocking send
        client.post()
                .uri("/logs")
                .bodyValue(log)
                .retrieve()
                .bodyToMono(Void.class)
                .onErrorContinue((ex, obj) -> System.err.println("Failed to send log: " + ex.getMessage()))
                .subscribe(); // fire-and-forget
    }
}
