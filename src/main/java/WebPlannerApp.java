import java.net.URI;

public class WebPlannerApp {
    public static void main(String[] args) throws Exception {
        ChatBackendService backend = new ChatBackendService();
        backend.addMessage("assistant", "You are an expert project planner. Please ask the user, step by step, all the questions you need to generate a detailed project execution plan and daily schedule. Start by asking your first question.");

        int port = resolvePort();
        WebServer server;
        try {
            server = new WebServer(port, backend);
        } catch (java.net.BindException be) {
            // Fallback to next port if default is busy
            port = (port == 8080 ? 8081 : port + 1);
            server = new WebServer(port, backend);
        }
        server.start();
        WebServer.openBrowser(new URI("http://localhost:" + port));
        System.out.println("Web UI available at http://localhost:" + port);
    }

    private static int resolvePort() {
        String prop = System.getProperty("planner.port");
        String env = System.getenv("PLANNER_PORT");
        String chosen = prop != null ? prop : env;
        if (chosen != null) {
            try { return Integer.parseInt(chosen); } catch (NumberFormatException ignored) {}
        }
        return 8080;
    }
}
