package com.inari.sms.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class AiClientTest {
    private MockWebServer server;
    private AiClient client;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new AiClient(new okhttp3.OkHttpClient());
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    public void fetchModelsMapsChatCompletionUrlAndSendsAuthorization() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"data\":[{\"id\":\"gpt-test\"}]}"));

        List<String> models = client.fetchModels(server.url("/v1/chat/completions/?tenant=demo").toString(), "secret-token");

        assertEquals(1, models.size());
        assertEquals("gpt-test", models.get(0));
        RecordedRequest request = server.takeRequest();
        assertEquals("/v1/models?tenant=demo", request.getPath());
        assertEquals("Bearer secret-token", request.getHeader("Authorization"));
    }

    @Test
    public void fetchModelsUsesBaseUrlWithoutDuplicatingVersionSegment() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"data\":[{\"id\":\"base-model\"}]}"));

        List<String> models = client.fetchModels(server.url("/v1/").toString(), null);

        assertEquals("base-model", models.get(0));
        assertEquals("/v1/models", server.takeRequest().getPath());
    }

    @Test
    public void fetchModelsUsesDirectModelsUrlAndSupportsOllamaResponse() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"models\":[{\"name\":\"llama-test\"}]}"));

        List<String> models = client.fetchModels(server.url("/api/tags?source=direct").toString(), "");

        assertEquals("llama-test", models.get(0));
        assertEquals("/api/tags?source=direct", server.takeRequest().getPath());
    }

    @Test
    public void fetchModelsUsesDirectModelsUrl() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"data\":[{\"id\":\"direct-model\"}]}"));

        List<String> models = client.fetchModels(server.url("/custom/models?region=one").toString(), null);

        assertEquals("direct-model", models.get(0));
        assertEquals("/custom/models?region=one", server.takeRequest().getPath());
    }

    @Test
    public void fetchModelsFallsBackToTopLevelArrayResponse() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(404));
        server.enqueue(new MockResponse().setBody("[\"array-model\"]"));

        List<String> models = client.fetchModels(server.url("/v1").toString(), null);

        assertEquals("array-model", models.get(0));
        assertEquals("/v1/models", server.takeRequest().getPath());
        assertEquals("/models", server.takeRequest().getPath());
    }

    @Test
    public void fetchModelsReportsAuthenticationErrorsWithoutExposingKey() throws Exception {
        server.enqueue(new MockResponse().setResponseCode(401));
        server.enqueue(new MockResponse().setResponseCode(401));
        server.enqueue(new MockResponse().setResponseCode(401));

        try {
            client.fetchModels(server.url("/").toString(), "private-key");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("HTTP 401"));
            assertTrue(e.getMessage().contains("API key"));
            assertFalse(e.getMessage().contains("private-key"));
            return;
        }
        throw new AssertionError("Expected model discovery to fail with an authentication error");
    }

    @Test
    public void fetchModelsReportsSuccessfulButUnrecognizedResponse() throws Exception {
        server.enqueue(new MockResponse().setBody("{\"unexpected\":true}"));

        try {
            client.fetchModels(server.url("/v1/models").toString(), null);
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("returned no models"));
            assertTrue(e.getMessage().contains("response format"));
            return;
        }
        throw new AssertionError("Expected an empty-model error");
    }
}