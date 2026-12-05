package lab.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShippingAppTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = ShippingApp.start(new InetSocketAddress("127.0.0.1", 0));
    }

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void reportsHealthy() throws Exception {
        assertResponse("GET", "/health", 200, "OK");
    }

    @Test
    void calculatesQuotesAtWeightBoundaries() throws Exception {
        assertResponse("GET", "/quote/500", 200, "400");
        assertResponse("GET", "/quote/501", 200, "550");
        assertResponse("GET", "/quote/750", 200, "550");
        assertResponse("GET", "/quote/20000", 200, "6250");
    }

    @Test
    void rejectsInvalidWeights() throws Exception {
        assertResponse("GET", "/quote/abc", 400, "Weight must be an integer");
        assertResponse("GET", "/quote/0", 400, "Weight must be between 1 and 20000 grams");
        assertResponse("GET", "/quote/20001", 400, "Weight must be between 1 and 20000 grams");
    }

    @Test
    void handlesMinimumWeightAndRejectsUnrepresentableWeights() throws Exception {
        assertResponse("GET", "/quote/1", 200, "400");
        assertResponse("GET", "/quote/-1", 400, "Weight must be between 1 and 20000 grams");
        assertResponse("GET", "/quote/2147483648", 400, "Weight must be an integer");
    }

    @Test
    void rejectsUnknownRoutesAndWrites() throws Exception {
        assertResponse("GET", "/missing", 404, "Not found");
        assertResponse("POST", "/quote/750", 405, "Method not allowed");
    }

    private void assertResponse(String method, String path, int status, String body) throws Exception {
        URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + path);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                .method(method, HttpRequest.BodyPublishers.noBody()).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode());
        assertEquals(body + "\n", response.body());
    }
}
