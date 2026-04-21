package com.vora.client;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class GroqClientManager {
    private static volatile GroqClientManager instance;
    private final OkHttpClient client;
    
    @Value("${groq.api.key}") private String apiKey;
    @Value("${groq.api.base-url}") private String baseUrl;

    private GroqClientManager() { this.client = new OkHttpClient(); }

    public static GroqClientManager getInstance() {
        if (instance == null) {
            synchronized (GroqClientManager.class) {
                if (instance == null) instance = new GroqClientManager();
            }
        }
        return instance;
    }
    
    public OkHttpClient getClient() { return client; }

    public String postToGroq(String endpoint, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request request = new Request.Builder()
            .url(baseUrl + endpoint)
            .header("Authorization", "Bearer " + apiKey)
            .post(body)
            .build();
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : "";
        }
    }
}