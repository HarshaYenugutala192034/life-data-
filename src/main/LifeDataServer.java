package main;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import model.PersonalDataStore;
import model.PipelineGraph;
import module1_string.StringAlgorithms;
import module2_suffix.SuffixStructures;
import module3_dp.DynamicProgramming;
import module4_flow.NetworkFlow;
import module5_np.NPCompleteness;
import module6_randomized.RandomizedParallel;
import org.bson.Document;
import storage.LifeDataService;
import util.IntArray;
import util.DynamicArray;
import util.JsonWriter;

/**
 * Lightweight embedded HTTP API Server bridging the pure Java DSA engine
 * to the React/Vite frontend and the configured data store.
 */
public class LifeDataServer {

    public static void main(String[] args) throws Exception {
        String dataDir = args.length > 0 ? args[0] : "data";
        String configuredPort = System.getenv("LIFEDATA_API_PORT");
        int port = args.length > 1 ? Integer.parseInt(args[1])
                : configuredPort == null || configuredPort.isBlank() ? 8080 : Integer.parseInt(configuredPort);
        LifeDataService service = LifeDataService.open(dataDir);
        try {
            startServer(service, port);
        } catch (IOException | RuntimeException e) {
            service.close();
            throw e;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(service::close));
    }

    public static HttpServer startServer(final PersonalDataStore store, int port) throws IOException {
        return startServer(LifeDataService.files(store), port);
    }

    public static HttpServer startServer(final LifeDataService service, int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);

        registerContext(server, "/api/health", exchange -> {
            if (handleOptions(exchange)) return;
            sendJson(exchange, 200, "{\"status\":\"ok\",\"app\":\"LifeData\",\"javaVersion\":"
                    + JsonWriter.escape(System.getProperty("java.version"))
                    + ",\"storage\":" + JsonWriter.escape(service.mode())
                    + ",\"writable\":" + service.writable() + "}");
        });

        registerContext(server, "/api/data", exchange -> {
            if (handleOptions(exchange)) return;
            sendJson(exchange, 200, service.load().toFullJson());
        });

        registerContext(server, "/api/records/", exchange -> {
            if (handleOptions(exchange)) return;
            try {
                String[] parts = exchange.getRequestURI().getPath().split("/");
                if (parts.length < 4 || parts.length > 5)
                    throw new IllegalArgumentException("Expected a collection and optional ID");
                String type = parts[3];
                Integer id = parts.length == 5 ? Integer.valueOf(parts[4]) : null;
                String method = exchange.getRequestMethod();
                if ("POST".equals(method) && id == null || "PUT".equals(method) && id != null) {
                    byte[] body = exchange.getRequestBody().readNBytes(65537);
                    if (body.length > 65536) throw new IllegalArgumentException("Record is too large");
                    Document input;
                    try {
                        input = Document.parse(new String(body, StandardCharsets.UTF_8));
                    } catch (RuntimeException e) {
                        throw new IllegalArgumentException("Expected a JSON object");
                    }
                    int saved = service.save(type, id, input);
                    sendJson(exchange, id == null ? 201 : 200, "{\"id\":" + saved + "}");
                } else if ("DELETE".equals(method) && id != null) {
                    service.delete(type, id);
                    sendJson(exchange, 200, "{\"deleted\":true}");
                } else {
                    sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                }
            } catch (IllegalArgumentException e) {
                sendJson(exchange, 400, "{\"error\":" + JsonWriter.escape(e.getMessage()) + "}");
            } catch (java.util.NoSuchElementException e) {
                sendJson(exchange, 404, "{\"error\":\"Record not found\"}");
            } catch (UnsupportedOperationException e) {
                sendJson(exchange, 405, "{\"error\":\"File mode is read-only\"}");
            } catch (RuntimeException e) {
                sendJson(exchange, 503, "{\"error\":\"Database operation failed\"}");
            }
        });

        registerContext(server, "/api/tests", exchange -> {
            if (handleOptions(exchange)) return;
            sendJson(exchange, 200, SelfTestRunner.runAllJson(service.load()));
        });

        registerContext(server, "/api/system/citation-flow", exchange -> {
            if (handleOptions(exchange)) return;
            DynamicArray<PipelineGraph.EdgeDef> edges = new DynamicArray<>();
            edges.add(new PipelineGraph.EdgeDef(0, 1, 3, 0));
            edges.add(new PipelineGraph.EdgeDef(0, 2, 2, 0));
            edges.add(new PipelineGraph.EdgeDef(1, 2, 1, 0));
            edges.add(new PipelineGraph.EdgeDef(1, 3, 2, 0));
            edges.add(new PipelineGraph.EdgeDef(2, 3, 3, 0));
            PipelineGraph graph = new PipelineGraph(4,
                new String[]{"Paper A", "Paper B", "Paper C", "Paper D"}, 0, 3, edges);
            sendJson(exchange, 200, "{\"graph\":" + graph.toJson()
                + ",\"flow\":" + NetworkFlow.edmondsKarp(graph).toJson() + "}");
        });

        registerContext(server, "/api/system/fuzzy", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            String word = getOrDefault(q, "word", "H3artRate");
            String[] candidates = getOrDefault(q, "candidates", "HeartRate,Steps,SleepDuration").split(",");
            if (word.length() > 100 || candidates.length == 0 || candidates.length > 30) {
                sendJson(exchange, 400, "{\"error\":\"Use a word up to 100 characters and at most 30 candidates\"}");
                return;
            }
            for (int i = 0; i < candidates.length; i++) candidates[i] = candidates[i].trim();
            sendJson(exchange, 200, DynamicProgramming.correctSensorJson(word, candidates));
        });

        // Module 1: String Algorithms
        registerContext(server, "/api/module1/search", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            String pattern = getOrDefault(q, "pattern", "running");
            String customText = getOrDefault(q, "text", "");
            boolean ci = !"false".equalsIgnoreCase(getOrDefault(q, "caseInsensitive", "true"));
            PersonalDataStore store = service.load();
            String text = customText.isEmpty() ? store.getCombinedNotesText() : customText;
            String multi = getOrDefault(q, "multi", "running,yoga,studying,cooking,heart rate");
            String[] multiPatterns = multi.split(",");

            String compare = StringAlgorithms.compareAllJson(text, pattern, ci);
            String acJson = StringAlgorithms.ahoCorasickSearch(text, multiPatterns, ci).toJson();
            String resp = "{\"search\":" + compare + ",\"ahoCorasick\":" + acJson
                    + ",\"textPreview\":" + JsonWriter.escape(text.length() > 1400 ? text.substring(0, 1400) : text) + "}";
            sendJson(exchange, 200, resp);
        });

        // Module 2: Suffix Structures
        registerContext(server, "/api/module2/analyze", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            String customText = getOrDefault(q, "text", "");
            PersonalDataStore store = service.load();
            String text = customText.isEmpty() ? store.getCombinedNotesText() : customText;
            String compare = getOrDefault(q, "compare", "Morning running and sunrise yoga keep heart rate steady and calm.");
            String query = getOrDefault(q, "query", "running");
            int minLen = parseInt(getOrDefault(q, "minLen", "5"), 5);
            sendJson(exchange, 200, SuffixStructures.analyzeJson(text, compare, query, minLen));
        });

        // Module 3: Dynamic Programming
        registerContext(server, "/api/module3/analyze", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            String sensorInput = getOrDefault(q, "sensor", "H3artRate");
            PersonalDataStore store = service.load();
            String seqA = getOrDefault(q, "seqA", "HEARTBEAT");
            String seqB = getOrDefault(q, "seqB", "HERTBATE");
            boolean local = "true".equalsIgnoreCase(getOrDefault(q, "local", "false"));
            int[] dims = parseIntArray(getOrDefault(q, "dims", "10,30,5,60,15"), new int[0]);
            int[] sosVals = parseIntArray(getOrDefault(q, "sos", "2,5,3,1,4,2,6,3"), new int[0]);
            boolean valid = dims.length >= 2 && dims.length <= 12 && sosVals.length == 8
                    && sensorInput.length() <= 100 && seqA.length() <= 100 && seqB.length() <= 100;
            for (int d : dims) if (d < 1 || d > 500) valid = false;
            if (!valid) {
                sendJson(exchange, 400, "{\"error\":\"Use 2–12 dimensions from 1 to 500, eight SOS values and sequences up to 100 characters\"}");
                return;
            }

            String correction = DynamicProgramming.correctSensorJson(sensorInput, store.getCanonicalSensorNames());
            String alignment = DynamicProgramming.alignmentJson(seqA, seqB, local, 2, -1, -2);
            String mcm = DynamicProgramming.matrixChainJson(dims);
            String obst = DynamicProgramming.optimalBSTJson(
                    new String[]{"Cooking", "Running", "Sleep", "Studying", "Yoga"},
                    new int[]{12, 30, 22, 26, 18});
            String tsp = DynamicProgramming.bitmaskTspJson(
                    new String[]{"Home", "Park", "Gym", "Library", "Market"},
                    new int[][]{
                        {0, 12, 18, 22, 15},
                        {12, 0, 10, 28, 20},
                        {18, 10, 0, 16, 14},
                        {22, 28, 16, 0, 11},
                        {15, 20, 14, 11, 0}
                    });
            String tree = DynamicProgramming.treeDpJson(
                    6,
                    new int[][]{{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 5}},
                    new int[]{40, 25, 35, 20, 30, 45});
            String sos = DynamicProgramming.sosDpJson(3, sosVals);

            String resp = "{\"correction\":" + correction
                    + ",\"alignment\":" + alignment
                    + ",\"matrixChain\":" + mcm
                    + ",\"optimalBst\":" + obst
                    + ",\"tsp\":" + tsp
                    + ",\"treeDp\":" + tree
                    + ",\"sosDp\":" + sos + "}";
            sendJson(exchange, 200, resp);
        });

        // Module 4: Network Flow
        registerContext(server, "/api/module4/analyze", exchange -> {
            if (handleOptions(exchange)) return;
            sendJson(exchange, 200, NetworkFlow.compareAllJson(service.load().pipeline));
        });

        // Module 5: NP-Completeness
        registerContext(server, "/api/module5/analyze", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            int budget = parseInt(getOrDefault(q, "budget", "120"), 120);
            budget = Math.max(30, Math.min(budget, 300));
            sendJson(exchange, 200, NPCompleteness.fullAnalysisJson(service.load().constraints, null, budget));
        });

        // Module 6: Randomized & Parallel
        registerContext(server, "/api/module6/analyze", exchange -> {
            if (handleOptions(exchange)) return;
            Map<String, String> q = parseQuery(exchange.getRequestURI().getRawQuery());
            long prime = parseLong(getOrDefault(q, "prime", "1000000007"), 1000000007L);
            int rounds = parseInt(getOrDefault(q, "rounds", "12"), 12);
            int k = parseInt(getOrDefault(q, "k", "4"), 4);
            long seed = parseLong(getOrDefault(q, "seed", "42"), 42L);
            PersonalDataStore store = service.load();

            IntArray stepsList = new IntArray();
            for (int i = 0; i < store.sensors.size(); i++) {
                String nm = store.sensors.get(i).sensorName;
                if ("Steps".equalsIgnoreCase(nm) || "St3ps".equalsIgnoreCase(nm)) {
                    stepsList.add((int) Math.round(store.sensors.get(i).value));
                }
            }
            IntArray scoresList = new IntArray();
            for (int i = 0; i < store.activities.size(); i++) {
                scoresList.add(store.activities.get(i).calories);
            }

            sendJson(exchange, 200, RandomizedParallel.fullAnalysisJson(
                    stepsList.toArray(), scoresList.toArray(), prime, rounds, k, seed));
        });

        server.setExecutor(null);
        server.start();
        System.out.println("LifeData API Server running at http://127.0.0.1:" + server.getAddress().getPort());
        System.out.println("Endpoints: /api/health, /api/data, /api/tests, /api/module1..6/*");
        return server;
    }

    private static void registerContext(HttpServer server, String path, HttpHandler handler) {
        server.createContext(path, exchange -> {
            try {
                handler.handle(exchange);
            } catch (RuntimeException e) {
                sendJson(exchange, 500, "{\"error\":\"Analysis or data loading failed\"}");
            }
        });
    }

    private static boolean handleOptions(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                try {
                    String k = URLDecoder.decode(pair.substring(0, eq), "UTF-8");
                    String v = URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                    map.put(k, v);
                } catch (Exception ignored) {
                }
            }
        }
        return map;
    }

    private static String getOrDefault(Map<String, String> map, String key, String fallback) {
        String v = map.get(key);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    private static int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return fallback; }
    }

    private static long parseLong(String s, long fallback) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return fallback; }
    }

    private static int[] parseIntArray(String s, int[] fallback) {
        try {
            String[] parts = s.split(",");
            int[] out = new int[parts.length];
            for (int i = 0; i < parts.length; i++) out[i] = Integer.parseInt(parts[i].trim());
            return out.length > 0 ? out : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
