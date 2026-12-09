package com.example.backend.unit.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.backend.client.RetrievalClient;
import com.example.backend.dto.retrieval.CreateSearchRequest;
import com.example.backend.dto.retrieval.SearchResponse;
import com.example.backend.dto.retrieval.SearchResult;
import com.sun.net.httpserver.HttpServer;

public class RetrievalClientTest {
    private HttpServer server;
    private RetrievalClient client;

    // before every test, create fake RetrievalClient
    @BeforeEach
    void startServer() throws IOException{
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.start();
        String URL = "http://localhost:" + server.getAddress().getPort();
        client = new RetrievalClient(URL);
    }

    @AfterEach
    void stopServer(){
        server.stop(0);
    }

    @Test
    void search_validReply_returnsResults(){
        String json = "{\"results\": [{\"title\": \"MARP\", \"page_number\": 12, \"url\": \"http://marp.pdf\", \"text\": \"Yes, late work loses marks\"}]}";
        
        // exchange is one request and reply (response)
        server.createContext("/search", exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "application/json"); // stating reply is in json
            exchange.sendResponseHeaders(200, json.length()); // status and length
            exchange.getResponseBody().write(json.getBytes()); //sending request body
            exchange.close();
        });

        CreateSearchRequest request = new CreateSearchRequest("Does late work lose marks?", 5);
        
        SearchResponse answer = client.search(request);

        SearchResult result = answer.getResults().get(0);

        assertThat(result.getTitle()).isEqualTo("MARP");
        assertThat(result.getPageNumber()).isEqualTo(12);
        assertThat(result.getText()).isEqualTo("Yes, late work loses marks");
        assertThat(result.getUrl()).isEqualTo("http://marp.pdf");

        
    }
}
