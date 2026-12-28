import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Lightweight demo server. All returned environmental values are simulated. */
public class HillySafeServer {
    private static final Path ROOT = Path.of(".").toAbsolutePath().normalize();
    private static final String JSON = "application/json; charset=utf-8";

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/status", ex -> respond(ex, 200, JSON,
                "{\"mode\":\"demonstration\",\"liveSensors\":false,\"message\":\"All readings are simulated\"}"));
        server.createContext("/api/readings", ex -> respond(ex, 200, JSON,
                "{\"location\":\"Khopasi\",\"demonstration\":true,\"readings\":[" +
                "{\"time\":\"09:00\",\"rainfallMm\":12.4,\"soilMoisturePct\":48,\"waterLevelCm\":31}," +
                "{\"time\":\"10:00\",\"rainfallMm\":18.7,\"soilMoisturePct\":51,\"waterLevelCm\":34}," +
                "{\"time\":\"11:00\",\"rainfallMm\":26.1,\"soilMoisturePct\":57,\"waterLevelCm\":39}," +
                "{\"time\":\"12:00\",\"rainfallMm\":31.8,\"soilMoisturePct\":63,\"waterLevelCm\":42}]}"));
        server.createContext("/api/risk", ex -> risk(ex));
        server.createContext("/", ex -> staticFile(ex));
        server.start();
        System.out.println("HillySafe demo is available at http://localhost:" + port);
        System.out.println("API: /api/status, /api/readings, POST /api/risk");
    }

    private static void risk(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            respond(ex, 405, JSON, "{\"error\":\"Use POST with rainfall, soilMoisture and waterLevel numeric values.\"}");
            return;
        }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            double rain = number(body, "rainfall");
            double soil = number(body, "soilMoisture");
            double water = number(body, "waterLevel");
            if (rain < 0 || rain > 100 || soil < 0 || soil > 100 || water < 0 || water > 100) {
                respond(ex, 400, JSON, "{\"error\":\"Inputs must be between 0 and 100.\"}");
                return;
            }
            int score = (int) Math.round(rain + soil * .4 + water * .3);
            String level = score < 45 ? "LOW" : score < 85 ? "MEDIUM" : "HIGH";
            respond(ex, 200, JSON, "{\"demonstration\":true,\"validatedForecast\":false,\"score\":" + score +
                    ",\"category\":\"" + level + "\",\"rule\":\"rainfall + 0.4*soilMoisture + 0.3*waterLevel; arbitrary prototype thresholds\"}");
        } catch (IllegalArgumentException err) {
            respond(ex, 400, JSON, "{\"error\":\"Provide numeric rainfall, soilMoisture and waterLevel fields.\"}");
        }
    }

    private static double number(String body, String key) {
        String marker = "\"" + key + "\"";
        int at = body.indexOf(marker);
        if (at < 0) throw new IllegalArgumentException("Missing field");
        int colon = body.indexOf(':', at + marker.length());
        if (colon < 0) throw new IllegalArgumentException("Missing value");
        int end = colon + 1;
        while (end < body.length() && Character.isWhitespace(body.charAt(end))) end++;
        int start = end;
        while (end < body.length() && (Character.isDigit(body.charAt(end)) || ".-+eE".indexOf(body.charAt(end)) >= 0)) end++;
        if (start == end) throw new IllegalArgumentException("Invalid value");
        try { return Double.parseDouble(body.substring(start, end)); }
        catch (NumberFormatException err) { throw new IllegalArgumentException("Invalid value"); }
    }

    private static void staticFile(HttpExchange ex) throws IOException {
        String requested = ex.getRequestURI().getPath();
        if (requested.equals("/")) requested = "/index.html";
        Path file = ROOT.resolve("." + requested).normalize();
        if (!file.startsWith(ROOT) || !Files.isRegularFile(file)) {
            respond(ex, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        String type = switch (file.getFileName().toString().substring(file.getFileName().toString().lastIndexOf('.') + 1)) {
            case "html" -> "text/html; charset=utf-8";
            case "css" -> "text/css; charset=utf-8";
            case "js" -> "text/javascript; charset=utf-8";
            default -> "application/octet-stream";
        };
        byte[] data = Files.readAllBytes(file);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.sendResponseHeaders(200, data.length);
        try (var out = ex.getResponseBody()) { out.write(data); }
    }

    private static void respond(HttpExchange ex, int status, String type, String message) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, data.length);
        try (var out = ex.getResponseBody()) { out.write(data); }
    }
}
