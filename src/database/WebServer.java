package database;

import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class WebServer {
    private final Database db;

    public WebServer(Database db) { this.db = db; }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::handle);   // event-driven
        server.start();
        System.out.println("Website running at http://localhost:" + port + "  (Ctrl+C to stop)");
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String query = ex.getRequestURI().getRawQuery();
            Map<String, String> q = Database.decode(query == null ? "" : query);
            boolean post = ex.getRequestMethod().equals("POST");
            // blocks other websites from changing your data
            if (post && !"yes".equals(ex.getRequestHeaders().getFirst("X-App"))) {
                send(ex, 403, "text/plain", "Forbidden");
                return;
            }
            if (path.equals("/")) {
                send(ex, 200, "text/html", Files.readString(Path.of("web/index.html")));
            } else if (path.equals("/api/schema")) {
                send(ex, 200, "application/json", array(db.tables().stream().map(this::schema)));
            } else if (path.equals("/api/rows")) {
                Table t = db.table(q.get("t"));
                List<Map<String, String>> rows = db.rows(t);
                // password values are never sent to the browser
                rows.forEach(r -> t.fields().stream().filter(f -> f.type().equals("password"))
                        .forEach(f -> r.remove(f.name())));
                send(ex, 200, "application/json", array(rows.stream().map(this::json)));
            } else if (path.equals("/api/add") && post) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                db.add(db.table(q.get("t")), Database.decode(body));
                send(ex, 200, "text/plain", "Saved");
            } else if (path.equals("/api/update") && post) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                db.update(db.table(q.get("t")), q.getOrDefault("id", ""), Database.decode(body));
                send(ex, 200, "text/plain", "Updated");
            } else if (path.equals("/api/delete") && post) {
                db.delete(db.table(q.get("t")), q.getOrDefault("id", ""));
                send(ex, 200, "text/plain", "Deleted");
            } else {
                send(ex, 404, "text/plain", "Not found");
            }
        } catch (IllegalArgumentException e) {
            send(ex, 400, "text/plain", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "text/plain", "Server error");
        }
    }

    private String schema(Table t) {
        String fields = array(t.fields().stream().map(f -> "{\"name\":" + quote(f.name())
                + ",\"type\":" + quote(f.type()) + ",\"optional\":" + f.optional() + "}"));
        return "{\"name\":" + quote(t.name()) + ",\"key\":" + quote(t.key()) + ",\"fields\":" + fields + "}";
    }

    private String json(Map<String, String> row) {
        return row.entrySet().stream().map(e -> quote(e.getKey()) + ":" + quote(e.getValue()))
                .collect(Collectors.joining(",", "{", "}"));
    }

    private static String array(java.util.stream.Stream<String> items) {
        return items.collect(Collectors.joining(",", "[", "]"));
    }

    private static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 32) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (var out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
