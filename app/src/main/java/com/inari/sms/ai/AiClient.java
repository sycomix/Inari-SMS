package com.inari.sms.ai;

import android.content.Context;
import com.inari.sms.SmsAutoResponderApp;
import com.inari.sms.util.crypto.EncryptedPrefs;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class AiClient {
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final OkHttpClient http;
    private final EncryptedPrefs prefs;

    public AiClient(Context ctx) {
        http = createHttpClient();
        prefs = SmsAutoResponderApp.get().getPrefs();
    }

    AiClient(OkHttpClient http) {
        this.http = http;
        prefs = null;
    }

    private static OkHttpClient createHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Automatically queries the API to detect available models.
     */
    public List<String> fetchModels(String url, String key) throws IOException {
        if (url == null || url.trim().isEmpty()) {
            throw new IOException("API URL is empty");
        }

        List<HttpUrl> targetUrls = buildModelsEndpointCandidates(url.trim());
        Integer lastHttpCode = null;
        Integer authFailureCode = null;
        boolean receivedSuccessfulResponse = false;
        boolean networkFailure = false;

        for (HttpUrl targetUrl : targetUrls) {
            try {
                Request.Builder builder = new Request.Builder().url(targetUrl).get();
                if (key != null && !key.trim().isEmpty()) {
                    builder.addHeader("Authorization", "Bearer " + key.trim());
                }
                try (Response res = http.newCall(builder.build()).execute()) {
                    if (res.isSuccessful() && res.body() != null) {
                        receivedSuccessfulResponse = true;
                        String body = res.body().string();
                        List<String> parsed = parseModelsResponse(body);
                        if (!parsed.isEmpty()) {
                            return parsed;
                        }
                    } else if (res.isSuccessful()) {
                        receivedSuccessfulResponse = true;
                    } else {
                        lastHttpCode = res.code();
                        if (res.code() == 401 || res.code() == 403) {
                            authFailureCode = res.code();
                        }
                    }
                }
            } catch (IOException ignored) {
                networkFailure = true;
            }
        }

        if (authFailureCode != null) {
            throw new IOException("Model discovery failed (HTTP " + authFailureCode
                    + "). Check the API key and model endpoint.");
        }
        if (receivedSuccessfulResponse) {
            throw new IOException("The API returned no models. Verify the model endpoint and response format.");
        }
        if (lastHttpCode != null) {
            throw new IOException("Model discovery failed (HTTP " + lastHttpCode
                    + "). Check the API URL and model endpoint.");
        }
        if (networkFailure) {
            throw new IOException("Could not connect to the API. Check the URL, network connection, and TLS configuration.");
        }
        throw new IOException("No model endpoint could be queried. Check the API URL.");
    }

    private List<HttpUrl> buildModelsEndpointCandidates(String baseUrl) throws IOException {
        HttpUrl parsed = HttpUrl.parse(baseUrl);
        if (parsed == null || !("http".equals(parsed.scheme()) || "https".equals(parsed.scheme()))) {
            throw new IOException("Invalid API URL. Enter a complete HTTP or HTTPS URL.");
        }

        Set<HttpUrl> candidates = new LinkedHashSet<>();
        HttpUrl endpoint = parsed;
        List<String> segments = endpoint.pathSegments();
        while (segments.size() > 1 && segments.get(segments.size() - 1).isEmpty()) {
            endpoint = endpoint.newBuilder().removePathSegment(segments.size() - 1).build();
            segments = endpoint.pathSegments();
        }
        int segmentCount = segments.size();
        String lastSegment = segmentCount == 0 ? "" : segments.get(segmentCount - 1);

        if ("models".equals(lastSegment) || "tags".equals(lastSegment)) {
            candidates.add(endpoint);
            return new ArrayList<>(candidates);
        }

        HttpUrl base = endpoint;
        if ("completions".equals(lastSegment)) {
            HttpUrl.Builder baseBuilder = endpoint.newBuilder().removePathSegment(segmentCount - 1);
            if (segmentCount > 1 && "chat".equals(segments.get(segmentCount - 2))) {
                baseBuilder.removePathSegment(segmentCount - 2);
            }
            base = baseBuilder.build();
        }

        addBaseEndpointCandidates(candidates, base);
        return new ArrayList<>(candidates);
    }

    private void addBaseEndpointCandidates(Set<HttpUrl> candidates, HttpUrl base) {
        candidates.add(appendPath(base, "models"));

        List<String> segments = base.pathSegments();
        int segmentCount = segments.size();
        if (segmentCount > 0 && "v1".equals(segments.get(segmentCount - 1))) {
            HttpUrl parent = base.newBuilder().removePathSegment(segmentCount - 1).build();
            candidates.add(appendPath(parent, "models"));
            candidates.add(appendPath(parent, "api", "tags"));
        } else {
            candidates.add(appendPath(base, "v1", "models"));
            candidates.add(appendPath(base, "api", "tags"));
        }
    }

    private HttpUrl appendPath(HttpUrl base, String... segments) {
        HttpUrl.Builder builder = base.newBuilder();
        for (String segment : segments) {
            builder.addPathSegment(segment);
        }
        return builder.build();
    }

    private List<String> parseModelsResponse(String jsonString) {
        List<String> list = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(jsonString);
            JSONArray data = root.optJSONArray("data");
            if (data == null) {
                data = root.optJSONArray("models");
            }
            addModelsFromArray(list, data);
        } catch (JSONException ignored) {
            try {
                addModelsFromArray(list, new JSONArray(jsonString));
            } catch (JSONException ignored2) {}
        }
        return list;
    }

    private void addModelsFromArray(List<String> list, JSONArray data) {
        if (data == null) {
            return;
        }
        for (int i = 0; i < data.length(); i++) {
            Object item = data.opt(i);
            String model = null;
            if (item instanceof JSONObject) {
                JSONObject object = (JSONObject) item;
                model = object.optString("id", object.optString("name", ""));
            } else if (item instanceof String) {
                model = (String) item;
            }
            if (model != null && !model.trim().isEmpty()) {
                list.add(model.trim());
            }
        }
    }

    public String generateReply(String sender, String body) throws IOException {
        String url = prefs.getString("api_url", "");
        String key = prefs.getString("api_key", "");
        String model = prefs.getString("model", "gpt-3.5-turbo");
        if (url.isEmpty() || key.isEmpty()) throw new IOException("API not configured");

        try {
            String prompt = "Sender: " + sender + "\nMessage: " + body + "\nReply short, polite, in user's language.";
            JSONObject msg = new JSONObject();
            msg.put("role", "user");
            msg.put("content", prompt);
            JSONArray msgs = new JSONArray();
            msgs.put(msg);
            JSONObject payload = new JSONObject();
            payload.put("model", model);
            payload.put("messages", msgs);

            RequestBody rb = RequestBody.create(payload.toString(), JSON);
            Request req = new Request.Builder()
                    .url(url)
                    .post(rb)
                    .addHeader("Authorization", "Bearer " + key)
                    .addHeader("Content-Type", "application/json")
                    .build();

            IOException last = null;
            for (int i = 0; i < 2; i++) {
                try (Response res = http.newCall(req).execute()) {
                    if (!res.isSuccessful() || res.body() == null) throw new IOException("HTTP " + res.code());
                    String json = res.body().string();
                    JSONObject obj = new JSONObject(json);
                    String content = obj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
                    return content.trim();
                } catch (IOException e) { last = e; }
            }
            throw last;
        } catch (JSONException e) {
            throw new IOException("JSON parsing error", e);
        }
    }

    public boolean validate() {
        try {
            String url = prefs.getString("api_url", "");
            String key = prefs.getString("api_key", "");
            String model = prefs.getString("model", "gpt-3.5-turbo");
            JSONObject msg = new JSONObject(); msg.put("role","user"); msg.put("content","ping");
            JSONArray msgs = new JSONArray(); msgs.put(msg);
            JSONObject payload = new JSONObject(); payload.put("model", model); payload.put("messages", msgs);
            RequestBody rb = RequestBody.create(payload.toString(), JSON);
            Request req = new Request.Builder().url(url).post(rb).addHeader("Authorization","Bearer "+key).addHeader("Content-Type","application/json").build();
            try (Response res = http.newCall(req).execute()) { return res.isSuccessful(); }
        } catch (Exception e) { return false; }
    }
}
