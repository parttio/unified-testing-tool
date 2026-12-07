// PROTOTYPE #768, throwaway: serves the player on 127.0.0.1, like the Replay's Unified Console (ConsoleEndpoint).
// Answers range requests, which a <video> needs to seek. Run from the repository root, JDK 21:
//   java unified-test-api/prototype/video-walkthrough/Serve.java
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Serve {
    static final Path ROOT = Path.of(System.getProperty("dir", "unified-test-api/prototype/video-walkthrough"))
            .toAbsolutePath().normalize();
    static final Map<String, String> TYPES = Map.of("html", "text/html; charset=utf-8", "js",
            "text/javascript; charset=utf-8", "css", "text/css; charset=utf-8", "json",
            "application/json; charset=utf-8", "webm", "video/webm");
    static final Pattern RANGE = Pattern.compile("bytes=(\\d*)-(\\d*)");

    public static void main(String[] args) throws IOException {
        int port = Integer.getInteger("port", 8768);
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        server.createContext("/", Serve::handle);
        server.start();
        System.out.println("Video Walkthrough prototype: http://127.0.0.1:" + port + "/  (Ctrl+C to stop)");
    }

    static void handle(HttpExchange ex) throws IOException {
        try (ex) {
            String p = ex.getRequestURI().getPath();
            Path file = ROOT.resolve(p.equals("/") ? "index.html" : p.substring(1)).normalize();
            if (!file.startsWith(ROOT) || !Files.isRegularFile(file)) {
                ex.sendResponseHeaders(404, -1);
                return;
            }
            String name = file.getFileName().toString();
            ex.getResponseHeaders().set("Content-Type",
                    TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1), "application/octet-stream"));
            ex.getResponseHeaders().set("Accept-Ranges", "bytes");
            byte[] body = Files.readAllBytes(file);
            String range = ex.getRequestHeaders().getFirst("Range");
            Matcher m = range == null ? null : RANGE.matcher(range);
            if (m != null && m.matches() && !(m.group(1).isEmpty() && m.group(2).isEmpty())) {
                int len = body.length;
                int from = m.group(1).isEmpty() ? len - Integer.parseInt(m.group(2)) : Integer.parseInt(m.group(1));
                int to = m.group(1).isEmpty() || m.group(2).isEmpty() ? len - 1
                        : Math.min(len - 1, Integer.parseInt(m.group(2)));
                if (from < 0 || from > to) {
                    ex.getResponseHeaders().set("Content-Range", "bytes */" + len);
                    ex.sendResponseHeaders(416, -1);
                    return;
                }
                ex.getResponseHeaders().set("Content-Range", "bytes " + from + "-" + to + "/" + len);
                ex.sendResponseHeaders(206, to - from + 1);
                ex.getResponseBody().write(body, from, to - from + 1);
                return;
            }
            ex.sendResponseHeaders(200, body.length);
            ex.getResponseBody().write(body);
        }
    }
}
