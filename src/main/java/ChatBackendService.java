import okhttp3.*;
import java.io.IOException;
import java.util.*;

public class ChatBackendService {
    private final List<Map<String, String>> conversation = new ArrayList<>();
    private final String endpoint = "https://aicafe.hcl.com/AICafeService/api/v1/subscription/openai/deployments/gpt-4.1/chat/completions?api-version=2024-12-01-preview";
    private final String apiKey = "b150c67c-587d-48aa-898a-0426b598e15c";

    public void addMessage(String role, String content) {
        Map<String, String> msg = new HashMap<>();
        msg.put("role", role);
        msg.put("content", content);
        conversation.add(msg);
    }

    public String callAIAndReturn() {
        OkHttpClient client = new OkHttpClient();
        StringBuilder messagesJson = new StringBuilder();
        messagesJson.append("[");
        for (int i = 0; i < conversation.size(); i++) {
            Map<String, String> msg = conversation.get(i);
            if (i > 0) messagesJson.append(",");
            messagesJson.append("{\"role\":\"").append(escapeJson(msg.get("role"))).append("\",\"content\":\"")
                    .append(escapeJson(msg.get("content"))).append("\"}");
        }
        messagesJson.append("]");
        String json = "{\"model\": \"gpt-4.1\",\"messages\":" + messagesJson.toString() + ",\"max_tokens\":256,\"temperature\": 0.7}";
        if (Debug.isEnabled()) {
            System.out.println("[DEBUG] Request JSON:");
            System.out.println(json);
        }
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(endpoint)
                .addHeader("api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();
        try (Response response = client.newCall(request).execute()) {
            String resp = response.body() != null ? response.body().string() : "";
            if (Debug.isEnabled()) {
                System.out.println("[DEBUG] Response (HTTP " + response.code() + "):");
                System.out.println(resp);
            }
            if (!response.isSuccessful()) {
                return "[AI Error: HTTP " + response.code() + "]";
            }
            return parseAIResponse(resp);
        } catch (IOException e) {
            return "[AI Error: " + e.getMessage() + "]";
        }
    }

    private String parseAIResponse(String json) {
        try {
            int choicesIdx = json.indexOf("\"choices\":");
            if (choicesIdx == -1) return "[No choices in response]";
            int contentIdx = json.indexOf("\"content\":", choicesIdx);
            if (contentIdx == -1) return "[No content in response]";
            int colonIdx = json.indexOf(':', contentIdx);
            int firstQuote = json.indexOf('"', colonIdx + 1);
            boolean escape = false;
            StringBuilder sb = new StringBuilder();
            for (int i = firstQuote + 1; i < json.length(); i++) {
                char c = json.charAt(i);
                if (c == '\\' && !escape) {
                    escape = true;
                } else if (c == '"' && !escape) {
                    break;
                } else {
                    sb.append(c);
                    escape = false;
                }
            }
            String result = sb.toString().replace("\\n", "\n").replace("\\\"", "\"");
            // Normalize CRLF/CR to LF
            result = result.replace("\r\n", "\n").replace("\r", "\n");
            return result;
        } catch (Exception e) {
            return "[Could not parse AI response]";
        }
    }

    public static List<String> extractSuggestions(String aiReply) {
        List<String> list = new ArrayList<>();
        String[] lines = aiReply.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.endsWith("?") || trimmed.startsWith("- ")) {
                String tileText = trimmed.replaceFirst("^- ", "");
                if (!tileText.isEmpty()) list.add(tileText);
            }
        }
        return list;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }
}
