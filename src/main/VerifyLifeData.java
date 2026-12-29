package main;

import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import model.PersonalDataStore;
import org.bson.Document;

/** Local integration check using sample files, with no MongoDB instance required. */
public final class VerifyLifeData {
    public static void main(String[] args) throws Exception {
        PersonalDataStore store = DataLoader.loadAll("data");
        HttpServer server = LifeDataServer.startServer(store, 0);
        try {
            int port = server.getAddress().getPort();
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            String[] paths = {"health", "data", "tests", "system/citation-flow", "system/fuzzy", "module1/search", "module2/analyze",
                "module3/analyze", "module4/analyze", "module5/analyze", "module6/analyze"};
            for (String path : paths) {
                HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/" + path))
                    .timeout(Duration.ofSeconds(30)).GET().build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() != 200)
                    throw new IllegalStateException(path + " returned " + response.statusCode());
                Document json = Document.parse(response.body());
                if ("tests".equals(path) && !Boolean.TRUE.equals(json.getBoolean("allPassed")))
                    throw new IllegalStateException("Engine tests failed: " + json.toJson());
                System.out.println("PASS " + path);
            }
            HttpRequest write = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/records/notes"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"date\":\"2026-01-01\",\"title\":\"Example\",\"body\":\"Test\"}"))
                .build();
            if (client.send(write, HttpResponse.BodyHandlers.ofString()).statusCode() != 405)
                throw new IllegalStateException("File mode should be read-only");
            System.out.println("PASS file-mode write response");
        } finally {
            server.stop(0);
        }
    }
}
