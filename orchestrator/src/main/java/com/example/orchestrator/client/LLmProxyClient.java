package com.example.orchestrator.client;

import com.example.orchestrator.dto.LLMproxy.CreateCouncilRequest;
import com.example.orchestrator.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.orchestrator.dto.LLMproxy.LLMproxyResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class LLmProxyClient {

  private final RestClient restClient;

  // The URL comes from app.llm-proxy-url in application.yaml (env var LLM_PROXY_URL).
  public LLmProxyClient(@Value("${app.llm-proxy-url}") String baseUrl) {
    this.restClient = RestClient.create(baseUrl);
  }

  public LLMproxyResponse generate(CreateLLMproxyRequest request) {
    return restClient
        .post()
        .uri("/llm/generate")
        .body(request)
        .retrieve()
        .body(LLMproxyResponse.class);
  }

  public List<LLMproxyResponse> generateCouncil(CreateCouncilRequest request) {
    return restClient
        .post()
        .uri("/llm/council")
        .body(request)
        .retrieve()
        .body(new ParameterizedTypeReference<List<LLMproxyResponse>>() {});
  }
}
