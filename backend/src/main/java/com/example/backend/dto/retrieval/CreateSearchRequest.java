package com.example.backend.dto.retrieval;

public class CreateSearchRequest {

    private String query;
    private int k;

    public CreateSearchRequest() {
    }

    public CreateSearchRequest(String query, int k) {
        this.query = query;
        this.k = k;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public int getK() {
        return k;
    }

    public void setK(int k) {
        this.k = k;
    }
}
