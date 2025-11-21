package com.example.predictionapp.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class HttpClientUtil {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static <T> T postJson(String url, Object body, String token, Class<T> responseClass) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            mapper.writeValue(os, body);
        }

        try (InputStream is = conn.getInputStream()) {
            return mapper.readValue(is, responseClass);
        }
    }

    public static String getText(String url, String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }
        try (InputStream is = conn.getInputStream()) {
            return new String(is.readAllBytes());
        }
    }
}
