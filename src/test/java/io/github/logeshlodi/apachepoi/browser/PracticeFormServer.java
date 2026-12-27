package io.github.logeshlodi.apachepoi.browser;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Serves the local practice pages in {@code src/test/resources/practice-pages} on
 * {@code http://127.0.0.1:<free port>/}, using the web server that ships with the JDK.
 *
 * <p>Why not open the HTML file with {@code file://}? Browsers treat file pages differently
 * (stricter security, no cookies), so a real local web server behaves like the live site.
 * Port 0 asks the operating system for any free port, so tests never clash on a busy port.
 */
public final class PracticeFormServer implements AutoCloseable {

    private static final String PAGES_FOLDER = "/practice-pages";

    private final HttpServer server;

    private PracticeFormServer(HttpServer server) {
        this.server = server;
    }

    /** Starts the server on a free port of the loopback address. */
    public static PracticeFormServer start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", PracticeFormServer::serve);
        server.start();
        return new PracticeFormServer(server);
    }

    /** Full address of a page, for example {@code url("student-registration.html")}. */
    public String url(String page) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + page;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try (exchange; InputStream page = path.contains("..")
                ? null
                : PracticeFormServer.class.getResourceAsStream(PAGES_FOLDER + path)) {
            if (page == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] body = page.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType(path));
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream responseBody = exchange.getResponseBody()) {
                responseBody.write(body);
            }
        }
    }

    private static String contentType(String path) {
        if (path.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (path.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (path.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }
}
