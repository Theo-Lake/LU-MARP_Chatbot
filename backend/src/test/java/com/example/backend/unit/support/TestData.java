package com.example.backend.unit.support;

import java.util.List;

import com.example.backend.dto.LLMproxy.LLMproxyResponse;
import com.example.backend.dto.message.CreateMessageRequest;
import com.example.backend.dto.retrieval.SearchResponse;
import com.example.backend.dto.retrieval.SearchResult;
import com.example.backend.model.Chat;
import com.example.backend.model.Message;
import com.example.backend.model.MessageRole;


// Builds test objects in one line so tests don't repeat setup code.

public final class TestData {

    // Private constructor is so nobody does new TestData only the static methods are used.
    private TestData() {}
    // its still written because no constructor means java auto make

    public static Chat chat() {
        return new Chat("Test chat");
    }

    public static Message message(String content, Chat chat, MessageRole role) {
        return new Message(content, chat, role, "test-model");
    }

    // What the frontend sends when the user asks a question.
    public static CreateMessageRequest messageRequest(String content, String model) {
        CreateMessageRequest request = new CreateMessageRequest();
        request.setContent(content);
        request.setModel(model);
        return request;
    }

    // One chunk returned by the retrieval service.
    public static SearchResult searchResult(String title, int page, String url, String text) {
        SearchResult result = new SearchResult();
        result.setTitle(title);
        result.setPageNumber(page);
        result.setUrl(url);
        result.setText(text);
        return result;
    }

    // The full retrieval response. "..." means you can pass 0, 1 or many results.
    public static SearchResponse searchResponse(SearchResult... results) {
        SearchResponse response = new SearchResponse();
        response.setResults(List.of(results));
        return response;
    }

    public static LLMproxyResponse llmResponse(String content, String model) {
        LLMproxyResponse response = new LLMproxyResponse();
        response.setContent(content);
        response.setModel(model);
        return response;
    }
}