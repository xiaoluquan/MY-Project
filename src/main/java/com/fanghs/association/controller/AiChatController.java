package com.fanghs.association.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    /** 与 application.yml 默认一致；环境变量若置空字符串会导致未配置，下面 buildUpstreamUrl 会再兜底 */
    @Value("${ai.api.url:https://api.deepseek.com/chat/completions}")
    private String apiUrl;

    @Value("${ai.api.key:}")
    private String apiKey;

    @PostConstruct
    public void init() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            apiKey = "sk-4a5f994490f945949290f76ac7f6bfed";
        }
    }

    @Value("${ai.api.model:gpt-3.5-turbo}")
    private String model;

    @Value("${ai.api.timeout:120000}")
    private int timeout;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String FALLBACK_AI_API_URL = "https://api.deepseek.com/chat/completions";

    /**
     * 解决 {@code no protocol:}：配置为空、或只写了 {@code host/path} 未带 {@code https://} 时仍可连接上游。
     */
    private URL buildUpstreamUrl() throws MalformedURLException {
        String s = apiUrl == null ? "" : apiUrl.trim();
        if (s.isEmpty()) {
            s = FALLBACK_AI_API_URL;
        } else if (!hasUrlScheme(s)) {
            s = "https://" + s;
        }
        return new URL(s);
    }

    private static boolean hasUrlScheme(String s) {
        int sep = s.indexOf("://");
        if (sep < 2) {
            return false;
        }
        for (int i = 0; i < sep; i++) {
            char c = s.charAt(i);
            if (!(Character.isLetter(c) || Character.isDigit(c) || c == '+' || c == '-' || c == '.')) {
                return false;
            }
        }
        return Character.isLetter(s.charAt(0));
    }

    private static String readStreamAsString(InputStream is) throws IOException {
        if (is == null) {
            return "";
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(line);
            }
            return sb.toString();
        }
    }

    /**
     * 部分推理服务（含魔搭）要求对话首条为 system 或 user，前端欢迎语常为 assistant，会导致 HTTP 400。
     */
    @SuppressWarnings("unchecked")
    private ArrayNode buildMessagesArray(Map<String, Object> request) {
        Object raw = request.get("messages");
        if (!(raw instanceof List)) {
            return null;
        }
        List<?> list = (List<?>) raw;
        ArrayNode arr = objectMapper.createArrayNode();
        boolean firstNonEmpty = true;
        for (Object item : list) {
            if (!(item instanceof Map)) {
                continue;
            }
            Map<String, Object> m = (Map<String, Object>) item;
            Object contentObj = m.get("content");
            String content = contentObj == null ? "" : String.valueOf(contentObj);
            if (content.trim().isEmpty()) {
                continue;
            }
            String role = m.get("role") == null ? "user" : String.valueOf(m.get("role"));
            if ("assistant".equals(role) && firstNonEmpty) {
                role = "system";
            }
            firstNonEmpty = false;
            ObjectNode msg = objectMapper.createObjectNode();
            msg.put("role", role);
            msg.put("content", content);
            arr.add(msg);
        }
        return arr.size() > 0 ? arr : null;
    }

    private void putOptionalNumberParams(ObjectNode requestBody, Map<String, Object> request) {
        if (request.containsKey("temperature")) {
            Object t = request.get("temperature");
            if (t instanceof Number) {
                requestBody.put("temperature", ((Number) t).doubleValue());
            }
        }
        if (request.containsKey("max_tokens")) {
            Object mt = request.get("max_tokens");
            if (mt instanceof Number) {
                requestBody.put("max_tokens", ((Number) mt).intValue());
            }
        }
    }

    /**
     * AI聊天接口，支持SSE流式返回（同步方式）
     * 兼容OpenAI格式
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<StreamingResponseBody> chat(@RequestBody Map<String, Object> request) {
        StreamingResponseBody stream = outputStream -> {
            HttpURLConnection connection = null;
            try {
                ObjectNode requestBody = objectMapper.createObjectNode();
                requestBody.put("model", model);
                requestBody.put("stream", true);

                ArrayNode messagesArray = buildMessagesArray(request);
                if (messagesArray == null) {
                    ObjectNode err = objectMapper.createObjectNode();
                    err.put("error", "请求中缺少有效的 messages");
                    outputStream.write(("data: " + err.toString() + "\n\n").getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                    return;
                }
                requestBody.set("messages", messagesArray);
                putOptionalNumberParams(requestBody, request);

                URL url = buildUpstreamUrl();
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "text/event-stream");
                if (apiKey != null && !apiKey.isEmpty()) {
                    connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                }
                connection.setDoOutput(true);
                connection.setConnectTimeout(timeout);
                connection.setReadTimeout(timeout);
                // 不设置 Accept-Encoding，让服务器返回原始数据；JDK 默认不压缩 HttpURLConnection

                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = objectMapper.writeValueAsBytes(requestBody);
                    os.write(input, 0, input.length);
                }

                int responseCode = connection.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    String upstreamDetail = readStreamAsString(connection.getErrorStream());
                    if (upstreamDetail.length() > 2000) {
                        upstreamDetail = upstreamDetail.substring(0, 2000) + "...";
                    }
                    String userFacing = "AI服务调用失败（HTTP " + responseCode + "）";
                    if (!upstreamDetail.isEmpty()) {
                        userFacing += "：" + upstreamDetail;
                    }
                    ObjectNode err = objectMapper.createObjectNode();
                    err.put("error", userFacing);
                    outputStream.write(("data: " + err.toString() + "\n\n").getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                    return;
                }

                // 直接字节管道，避免 BufferedReader 行缓冲导致的延迟
                try (InputStream upstream = connection.getInputStream()) {
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = upstream.read(buf)) != -1) {
                        outputStream.write(buf, 0, len);
                        outputStream.flush();
                    }
                }

            } catch (Exception e) {
                try {
                    String errorJson = "{\"error\":\"" + e.getMessage().replace("\"", "\\\"") + "\"}";
                    String errorData = "data: " + errorJson + "\n\n";
                    outputStream.write(errorData.getBytes("UTF-8"));
                    outputStream.flush();
                } catch (Exception ex) {
                    // 忽略写入错误
                }
            } finally {
                if (connection != null) {
                    try {
                        connection.disconnect();
                    } catch (Exception e) {
                        // 忽略
                    }
                }
            }
        };

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_EVENT_STREAM);
        headers.setCacheControl("no-cache");
        headers.set("X-Accel-Buffering", "no");

        return new ResponseEntity<>(stream, headers, HttpStatus.OK);
    }

    /**
     * 非流式聊天接口
     */
    @PostMapping(value = "/chat/completions", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> chatCompletions(@RequestBody Map<String, Object> request) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", model);
            requestBody.put("stream", false);

            ArrayNode messagesArray = buildMessagesArray(request);
            if (messagesArray == null) {
                ObjectNode errorResponse = objectMapper.createObjectNode();
                errorResponse.put("error", "请求中缺少有效的 messages");
                return new ResponseEntity<>(errorResponse.toString(), HttpStatus.BAD_REQUEST);
            }
            requestBody.set("messages", messagesArray);
            putOptionalNumberParams(requestBody, request);

            URL url = buildUpstreamUrl();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            if (apiKey != null && !apiKey.isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            }
            connection.setDoOutput(true);
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = objectMapper.writeValueAsBytes(requestBody);
                os.write(input, 0, input.length);
            }

            int code = connection.getResponseCode();
            String body;
            if (code >= 200 && code < 300) {
                body = readStreamAsString(connection.getInputStream());
            } else {
                body = readStreamAsString(connection.getErrorStream());
                if (body.isEmpty()) {
                    body = "{\"error\":\"HTTP " + code + "\"}";
                }
            }

            connection.disconnect();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpStatus status = (code >= 200 && code < 300) ? HttpStatus.OK : HttpStatus.BAD_GATEWAY;
            return new ResponseEntity<>(body, headers, status);

        } catch (Exception e) {
            ObjectNode errorResponse = objectMapper.createObjectNode();
            errorResponse.put("error", e.getMessage());
            return new ResponseEntity<>(errorResponse.toString(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
