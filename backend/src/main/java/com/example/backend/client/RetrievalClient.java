package com.example.backend.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.example.backend.dto.retrieval.CreateSearchRequest;
import com.example.backend.dto.retrieval.SearchResponse;

@Component
public class RetrievalClient {

    private final RestClient restClient = RestClient.create("http://retrieval-service:8003");

    public SearchResponse search(CreateSearchRequest request) {
        return restClient.post().uri("/search").body(request).retrieve().body(SearchResponse.class);
    }
}
