package ilp.cw.ilp_cw2;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

public class EndpointConfig {
    private final WebClient client;
    public EndpointConfig()
    {
        // this.client = WebClient.create(System.getenv().getOrDefault("ILP_ENDPOINT", "https://ilp-rest-2025-bvh6e9hschfagrgy.ukwest-01.azurewebsites.net"));
        this.client = WebClient.create(System.getenv().getOrDefault("ILP_ENDPOINT", "http://localhost:9090"));
    }
    public <T> List<T> retrieveFromEndpoint(Class<T> classType, String endpointUri)
    {
        return client.get()
                .uri(endpointUri)
                .retrieve()
                .bodyToFlux(classType)
                .collectList()
                .block();
    }
}
