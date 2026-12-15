package com.example.orchestrator.unit.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orchestrator.client.LLmProxyClient;
import com.example.orchestrator.dto.LLMproxy.CreateLLMproxyRequest;
import com.example.orchestrator.dto.LLMproxy.LLMproxyResponse;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class LLmProxyClientTest {

  private HttpServer server;
  private LLmProxyClient client;

  // before every test, create fake llmProxyServer
  @BeforeEach
  void startServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
    server.start();
    String URL = "http://localhost:" + server.getAddress().getPort();
    client = new LLmProxyClient(URL);
  }

  @AfterEach
  void stopServer() {
    server.stop(0);
  }

  @Test
  void generate_validReply_returnsAnswer() {
    String json = "{\"model\": \"test-model\", \"content\": \"Hello\"}";

    // exchange is one request and reply (response)
    server.createContext(
        "/llm/generate",
        exchange -> {
          exchange
              .getResponseHeaders()
              .set("Content-Type", "application/json"); // stating reply is in json
          exchange.sendResponseHeaders(200, json.length()); // status and length
          exchange.getResponseBody().write(json.getBytes()); // sending request body
          exchange.close();
        });

    // creating request

    CreateLLMproxyRequest request = new CreateLLMproxyRequest();

    request.setModel("test-model");
    request.setMessages(List.of()); // empty list because fake server doesnt care

    // calling fake llmproxy with request
    LLMproxyResponse answer = client.generate(request);

    assertThat(answer.getContent()).isEqualTo("Hello");
    assertThat(answer.getModel()).isEqualTo("test-model");
  }
}
