import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.awt.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WebServer {
    private final HttpServer server;
    private final ChatBackendService backend;

    public WebServer(int port, ChatBackendService backend) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.backend = backend;
        registerContexts();
    }

    private void registerContexts() {
        server.createContext("/", new StaticHandler("web/index.html", "text/html"));
        server.createContext("/static/styles.css", new StaticHandler("web/styles.css", "text/css"));
        server.createContext("/static/app.js", new StaticHandler("web/app.js", "application/javascript"));
        server.createContext("/api/message", new MessageHandler());
    }

    public void start() {
        server.setExecutor(null);
        server.start();
    }

    public void stop(int delay) {
        server.stop(delay);
    }

    private static class StaticHandler implements HttpHandler {
        private final String resourcePath;
        private final String contentType;
        StaticHandler(String resourcePath, String contentType) {
            this.resourcePath = resourcePath;
            this.contentType = contentType;
        }
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            try (InputStream is = getResourceStream(resourcePath)) {
                if (is == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                byte[] bytes = is.readAllBytes();
                exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        }
        private InputStream getResourceStream(String path) {
            // Try classpath first
            InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
            if (is != null) return is;
            // Dev fallback: read from source tree when running via mvn exec:java
            try {
                java.nio.file.Path p = java.nio.file.Paths.get("src", "main", "resources", path);
                if (java.nio.file.Files.exists(p)) {
                    return java.nio.file.Files.newInputStream(p);
                }
            } catch (Exception ignored) {}
            System.out.println("[WebServer] Resource not found: " + path);
            return null;
        }
    }

    private class MessageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String message = parseJsonField(body, "message");
            if (message == null || message.isBlank()) {
                exchange.sendResponseHeaders(400, -1);
                return;
            }
            backend.addMessage("user", message);
            String reply = backend.callAIAndReturn();
            backend.addMessage("assistant", reply);
            Map<String, Object> payload = new HashMap<>();
            payload.put("reply", reply);
            payload.put("suggestions", ChatBackendService.extractSuggestions(reply));
            byte[] resp = toJson(payload).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        }

        private String parseJsonField(String json, String field) {
            String key = "\"" + field + "\"";
            int idx = json.indexOf(key);
            if (idx == -1) return null;
            int colon = json.indexOf(':', idx);
            int startQuote = json.indexOf('"', colon + 1);
            int endQuote = json.indexOf('"', startQuote + 1);
            if (startQuote == -1 || endQuote == -1) return null;
            return json.substring(startQuote + 1, endQuote);
        }

        private String toJson(Map<String, Object> map) {
            String reply = (String) map.get("reply");
            @SuppressWarnings("unchecked")
            java.util.List<String> suggestions = (java.util.List<String>) map.get("suggestions");
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"reply\":\"").append(escapeJson(reply)).append("\",");
            sb.append("\"suggestions\":[");
            for (int i = 0; i < suggestions.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append("\"").append(escapeJson(suggestions.get(i))).append("\"");
            }
            sb.append("]}");
            return sb.toString();
        }

        private String escapeJson(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        }
    }

    public static void openBrowser(URI uri) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(uri);
            }
        } catch (Exception ignored) { }
    }
}
