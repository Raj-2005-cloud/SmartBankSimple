package com.smartbank.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * HTTP Handler that serves static files (HTML, CSS, JS) from the 'web/' directory.
 */
public class StaticFileHandler implements HttpHandler {
    private final Path staticDir;

    public StaticFileHandler(String staticPath) {
        this.staticDir = Paths.get(staticPath).toAbsolutePath().normalize();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        } else if (path.equals("/dashboard")) {
            path = "/dashboard.html";
        }

        // Clean relative path safely
        String relativePath = path.startsWith("/") ? path.substring(1) : path;
        Path resolvedPath = staticDir.resolve(relativePath).normalize();

        // Prevent path traversal outside static root
        if (!resolvedPath.startsWith(staticDir) || !Files.exists(resolvedPath) || Files.isDirectory(resolvedPath)) {
            String notFoundResponse = "<h1>404 Not Found</h1><p>SmartBank could not find: " + path + "</p>";
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            byte[] bytes = notFoundResponse.getBytes();
            exchange.sendResponseHeaders(404, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
            return;
        }

        String mimeType = getMimeType(resolvedPath.toString());
        exchange.getResponseHeaders().set("Content-Type", mimeType);
        exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");

        byte[] fileBytes = Files.readAllBytes(resolvedPath);
        exchange.sendResponseHeaders(200, fileBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(fileBytes);
        }
    }

    private String getMimeType(String filename) {
        if (filename.endsWith(".html")) return "text/html; charset=UTF-8";
        if (filename.endsWith(".css")) return "text/css; charset=UTF-8";
        if (filename.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (filename.endsWith(".json")) return "application/json; charset=UTF-8";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".svg")) return "image/svg+xml";
        if (filename.endsWith(".ico")) return "image/x-icon";
        return "text/plain; charset=UTF-8";
    }
}
