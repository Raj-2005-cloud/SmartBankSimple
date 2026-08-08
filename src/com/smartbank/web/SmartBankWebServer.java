package com.smartbank.web;

import com.smartbank.service.BankManager;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP Web Server for SmartBank using Java 17 com.sun.net.httpserver.
 * Requires NO external dependencies and runs anywhere with standard Java!
 */
public class SmartBankWebServer {
    private final BankManager bankManager;
    private final int preferredPort;
    private final String webStaticDir;
    private HttpServer server;
    private int actualPort;

    public SmartBankWebServer(BankManager bankManager, int port, String webStaticDir) {
        this.bankManager = bankManager;
        this.preferredPort = port;
        this.webStaticDir = webStaticDir;
    }

    public SmartBankWebServer(BankManager bankManager) {
        this(bankManager, 8080, "web");
    }

    public void start() throws IOException {
        int port = preferredPort;
        boolean bound = false;

        // Try preferred port and fallback to alternatives if already occupied
        while (!bound && port < preferredPort + 10) {
            try {
                server = HttpServer.create(new InetSocketAddress(port), 0);
                actualPort = port;
                bound = true;
            } catch (IOException e) {
                port++;
            }
        }

        if (!bound) {
            throw new IOException("Could not bind SmartBank Web Server to any port between " + preferredPort + " and " + port);
        }

        // Verify web static directory exists, fallback to current or project dir if needed
        String resolvedDir = webStaticDir;
        if (!new File(resolvedDir).exists()) {
            if (new File("SmartBankSimple/web").exists()) {
                resolvedDir = "SmartBankSimple/web";
            } else if (new File("../web").exists()) {
                resolvedDir = "../web";
            }
        }

        // Setup routing
        StaticFileHandler staticHandler = new StaticFileHandler(resolvedDir);
        ApiHandler apiHandler = new ApiHandler(bankManager);

        server.createContext("/", staticHandler);
        server.createContext("/dashboard", staticHandler);
        server.createContext("/api/", apiHandler);

        // Configure multi-threaded executor for handling concurrent clients
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("===============================================================");
        System.out.printf("  🚀 SMARTBANK WEB SERVER RUNNING AT: http://localhost:%d\n", actualPort);
        System.out.printf("  🌐 Static Assets Served From     : %s\n", new File(resolvedDir).getAbsolutePath());
        System.out.println("  🔗 Open http://localhost:" + actualPort + " in your browser!");
        System.out.println("===============================================================");
    }

    public void stop() {
        if (server != null) {
            server.stop(1);
            System.out.println("SmartBank Web Server stopped.");
        }
    }

    public int getActualPort() {
        return actualPort;
    }
}
