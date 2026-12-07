package com.example.backend.client;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.LLMproxy.CreateCouncilRequest;
import com.example.backend.dto.LLMproxy.CreateLLMproxyRequest;

@Component
public class LLmProxyClient {

    private final RestClient restClient = RestClient.create("http://llmproxy:8000");

    public LLMproxyResponse generate(CreateLLMproxyRequest request) {
        return restClient.post().uri("/llm/generate").body(request).retrieve().body(LLMproxyResponse.class);
    }

    public List<LLMproxyResponse> generateCouncil(CreateCouncilRequest request) {
        return restClient.post().uri("/llm/council").body(request).retrieve()
                .body(new ParameterizedTypeReference<List<LLMproxyResponse>>() {});
    }
}
