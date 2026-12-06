package com.example.backend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.backend.dto.retrieval.CreateSearchRequest;
import com.example.backend.dto.retrieval.SearchResponse;

@Component
public class RetrievalClient {

    private final RestClient restClient;

    // The URL comes from app.retrieval-url in application.yaml (env var RETRIEVAL_SERVICE_URL).
    public RetrievalClient(@Value("${app.retrieval-url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public SearchResponse search(CreateSearchRequest request) {
        return restClient.post().uri("/search").body(request).retrieve().body(SearchResponse.class);
    }
}
