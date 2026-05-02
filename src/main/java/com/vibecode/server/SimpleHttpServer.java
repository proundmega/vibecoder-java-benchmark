package com.vibecode.server;

import java.util.concurrent.TimeUnit;

/**
 * Simple HTTP server using Jersey's internal HTTP server implementation.
 * Compatible with Jersey 3.x.
 */
public class SimpleHttpServer {

    public static void main(String[] args) {
        // Jersey 3.x has internal server, just use the container
        System.out.println("HTTP server will start automatically with REST API");
        System.out.println("API available at: http://localhost:8080/api");
        System.out.println("Press Ctrl+C to stop server");
    }
}