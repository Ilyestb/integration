package services;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class LocalStripeReturnServer {

    private HttpServer server;

    public final CompletableFuture<String> sessionIdFuture = new CompletableFuture<>();
    public final CompletableFuture<Boolean> cancelFuture = new CompletableFuture<>();

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/stripe/success", ex -> {
            try {
                String sessionId = getQueryParam(ex.getRequestURI(), "session_id");
                respondOk(ex, "✅ Paiement reçu. Vous pouvez fermer cette page.");

                if (sessionId != null && !sessionId.isBlank()) {
                    sessionIdFuture.complete(sessionId);
                } else {
                    sessionIdFuture.completeExceptionally(
                            new RuntimeException("session_id manquant")
                    );
                }
            } catch (Exception err) {
                // En cas d'erreur : répondre quand même + compléter future en erreur
                safeRespond500(ex, "Erreur interne: " + err.getMessage());
                sessionIdFuture.completeExceptionally(err);
            }
        });

        server.createContext("/stripe/cancel", ex -> {
            try {
                respondOk(ex, "❌ Paiement annulé. Vous pouvez fermer cette page.");
                cancelFuture.complete(true);

                if (!sessionIdFuture.isDone()) {
                    sessionIdFuture.complete(null);
                }
            } catch (Exception err) {
                safeRespond500(ex, "Erreur interne: " + err.getMessage());
                cancelFuture.completeExceptionally(err);
                if (!sessionIdFuture.isDone()) sessionIdFuture.complete(null);
            }
        });

        server.start();
    }

    public void stop() {
        if (server != null) server.stop(0);
    }

    private static void respondOk(HttpExchange ex, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void safeRespond500(HttpExchange ex, String body) {
        try {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            ex.sendResponseHeaders(500, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception ignored) {
            // si même la réponse échoue, on ignore
        }
    }

    private static String getQueryParam(URI uri, String key) {
        String q = uri.getQuery();
        if (q == null) return null;

        for (String p : q.split("&")) {
            String[] kv = p.split("=");
            if (kv.length == 2 && kv[0].equals(key)) return kv[1];
        }
        return null;
    }
}