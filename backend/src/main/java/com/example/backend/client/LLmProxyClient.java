package com.example.backend.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;

@Component
public class LLmProxyClient {

    private final RestClient restClient = RestClient.create("http://llmproxy:8000");

    public LLMproxyResponse generate(CreateLLMproxyRequest request) {
        return restClient.post().uri("/llm/generate").body(request).retrieve().body(LLMproxyResponse.class);
    }
}
