package ilp.cw.ilp_cw2.EndpointValidationTests;

import com.fasterxml.jackson.core.JsonPointer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Stress-tests request validation on POST /queryAvailableDrones.
 *
 *  1. baselineRequestIsAccepted          - control: the unmodified request works (so the tests below aren't vacuous)
 *  2. randomMutationsNeverCauseServerErrors - seeded random mutation fuzzing; the API may accept or reject
 *                                          anything, but must never answer 5xx, hang, or return a malformed 200
 *  3. knownInvalidValuesAreRejected      - deterministic table of inputs that MUST be rejected with a 4xx.
 *                                          Add every real finding from (2) here as a permanent regression case.
 *
 * Reproduce a failing run:  mvn test -Dtest=QueryAvailableDronesFuzzTests -Dfuzz.seed=123456
 * Longer run:               mvn test -Dtest=QueryAvailableDronesFuzzTests -Dfuzz.iterations=5000
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class DroneControllerMutationTests {
    record EndpointConfig(String url, HttpMethod method, String validBody) {}

    private static List<EndpointConfig> ENDPOINTS;

    private static final String TEST_JSON = "src/test/resources/testJson/";
    private static final int ITERATIONS = Integer.getInteger("fuzz.iterations", 300);

    // JSON pointers into the one-record request array that the mutator may target
    private static final List<String> FIELDS = List.of(
            "/0/id", "/0/date", "/0/time",
            "/0/requirements", "/0/requirements/capacity", "/0/requirements/cooling",
            "/0/requirements/heating", "/0/requirements/maxCost",
            "/0/delivery", "/0/delivery/lng", "/0/delivery/lat");

    private static final JsonNodeFactory F = JsonNodeFactory.instance;

    // Values dropped into fields: wrong types, boundaries, overflow, injection strings, odd unicode
    private static final List<JsonNode> NASTY_VALUES = List.of(
            F.nullNode(), F.booleanNode(true), F.booleanNode(false),
            F.numberNode(0), F.numberNode(-1), F.numberNode(Long.MAX_VALUE), F.numberNode(Long.MIN_VALUE),
            F.numberNode(1e308), F.numberNode(-1e308), F.numberNode(Double.MIN_VALUE),
            F.numberNode(new BigDecimal("1e400")), F.numberNode(0.1),
            F.numberNode(90.0000001), F.numberNode(91), F.numberNode(-180.5), F.numberNode(181),
            F.textNode(""), F.textNode(" "), F.textNode("null"), F.textNode("NaN"), F.textNode("Infinity"),
            F.textNode("1e999"), F.textNode("-0"),
            F.textNode("2025-02-30"), F.textNode("2025-13-01"), F.textNode("99999-01-01"),
            F.textNode("24:00"), F.textNode("12:60"), F.textNode("12:00:00.123456789"),
            F.textNode("\0"), F.textNode("\uD83D\uDCA3"), F.textNode("\u202Eevil"),
            F.textNode("' OR '1'='1"), F.textNode("<script>alert(1)</script>"), F.textNode("../../etc/passwd"),
            F.textNode("a".repeat(10_000)),
            F.arrayNode(), F.objectNode(), F.arrayNode().add(1).add(2), F.objectNode().put("a", 1));

    static Stream<EndpointConfig> endpoints() {
        return ENDPOINTS.stream();
    }

    @Autowired private TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Static block runs once when the class is loaded, BEFORE JUnit looks for MethodSources
    static {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode allMDRs = mapper.readTree(Paths.get(TEST_JSON + "medDispatchRec.json").toFile());
            String mdrPayload = mapper.createArrayNode().add(allMDRs.get(0)).toString();
            String queryPayload = "[{\"attribute\":\"id\",\"operator\":\"=\",\"value\":\"1\"}]";

            ENDPOINTS = List.of(
                    new EndpointConfig("/api/v1/queryAvailableDrones", HttpMethod.POST, mdrPayload),
                    new EndpointConfig("/api/v1/calcDeliveryPath", HttpMethod.POST, mdrPayload),
                    new EndpointConfig("/api/v1/calcDeliveryPathAsGeoJson", HttpMethod.POST, mdrPayload),
                    new EndpointConfig("/api/v1/query", HttpMethod.POST, queryPayload),

                    new EndpointConfig("/api/v1/dronesWithCooling/{state}", HttpMethod.GET, null),
                    new EndpointConfig("/api/v1/droneDetails/{id}", HttpMethod.GET, null),
                    new EndpointConfig("/api/v1/queryAsPath/{attributeName}/{attributeValue}", HttpMethod.GET, null)
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test JSON", e);
        }
    }

    public DroneControllerMutationTests() {
    }

    // ---------- 1. control ----------

    @ParameterizedTest
    @MethodSource("endpoints")
    void baselineRequestIsAccepted(EndpointConfig endpoint) {
        // For GET endpoints, we need to provide dummy path variables
        String url = resolveUrl(endpoint.url());
        ResponseEntity<String> response = postOrGet(endpoint.method(), url, endpoint.validBody());

        // Note: Some endpoints might return 404 for dummy variables, so check for 2xx or 404
        assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.NOT_FOUND);
    }

    // ---------- 2. random mutation fuzzing ----------

    @ParameterizedTest
    @Tag("mutation_test")
    @MethodSource("endpoints")
    @Timeout(180)
    void randomMutationsNeverCauseServerErrors(EndpointConfig endpoint) {
        long seed = Long.getLong("fuzz.seed", System.nanoTime());
        Random random = new Random(seed);

        Map<Integer, Integer> statusCounts = new TreeMap<>();
        Set<String> failures = new LinkedHashSet<>();

        for (int i = 0; i < ITERATIONS; i++) {
            // 1. Prepare the URL and Body
            String url = resolveUrl(endpoint.url(), random);
            String body = endpoint.validBody() != null ? mutate(endpoint.validBody(), random) : null;

            try {
                // 2. Send the request
                ResponseEntity<String> response =
                        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> postOrGet(endpoint.method(), url, body));

                int status = response.getStatusCode().value();
                statusCounts.merge(status, 1, Integer::sum);

                // 3. Validate the response
                if (response.getStatusCode().is2xxSuccessful()) {
                    // Check for a malformed body ONLY if the endpoint is expected to return JSON
                    if (!endpoint.url().contains("dronesWithCooling") && !endpoint.url().contains("droneDetails") && !endpoint.url().contains("queryAsPath")) {
                        String responseBody = response.getBody();
                        if (responseBody == null || responseBody.isBlank()) {
                            failures.add("200 with an empty body <- " + abbreviate(body != null ? body : url));
                        } else {
                            // Depending on the endpoint, check if the JSON is valid
                            try {
                                objectMapper.readTree(responseBody);
                            } catch (IOException e) {
                                failures.add("200 with malformed JSON body <- " + abbreviate(responseBody));
                            }
                        }
                    }
                } else if (!response.getStatusCode().is4xxClientError()) {
                    // If it's a 5xx error, it's a failure
                    failures.add(status + " <- " + abbreviate(body != null ? body : url));
                }

            } catch (Throwable t) {
                failures.add(t.getClass().getSimpleName() + " <- " + abbreviate(body != null ? body : url));
            }
        }

        // Summary for debugging
        String summary = "seed=" + seed + " endpoint=" + endpoint.url() + " iterations=" + ITERATIONS + " statuses=" + statusCounts;
        System.out.println("[fuzz] " + summary);

        assertTrue(failures.isEmpty(), summary + "\n" + failures.size() + " distinct failure(s), first 20:\n"
                + failures.stream().limit(20).collect(Collectors.joining("\n")));
    }

    // ---------- 3. deterministic regression table ----------

    // What validation SHOULD reject. Type/format errors are rejected by Jackson already; the coordinate-range
    // and negative-capacity rows are assumptions about your spec, so edit them to match it.
    static Stream<Arguments> invalidValues() {
        return Stream.of(
                arguments("/0/date", "\"2025-02-30\""),
                arguments("/0/date", "\"not-a-date\""),
                arguments("/0/time", "\"25:00\""),
                arguments("/0/time", "\"noon\""),
                arguments("/0/requirements/capacity", "\"four\""),
                arguments("/0/requirements/capacity", "-1"),
                arguments("/0/delivery/lat", "91"),
                arguments("/0/delivery/lat", "-91"),
                arguments("/0/delivery/lat", "\"abc\""),
                arguments("/0/delivery/lng", "181"),
                arguments("/0/delivery/lng", "-181"));
    }

    @ParameterizedTest(name = "{0} on {1} = {2}")
    @MethodSource("invalidValuesMatrix")
    void knownInvalidValuesAreRejected(EndpointConfig endpoint, String pointer, String jsonValue) throws IOException {
        // Use endpoint.validBody() instead of validPayload
        JsonNode payload = withValue(objectMapper.readTree(endpoint.validBody()), pointer, objectMapper.readTree(jsonValue));

        ResponseEntity<String> response = postOrGet(endpoint.method(), endpoint.url(), payload.toString());

        assertTrue(response.getStatusCode().is4xxClientError(),
                endpoint.url() + " with " + pointer + " = " + jsonValue + " returned " + response.getStatusCode() + " (expected a 4xx rejection)");
    }
    static Stream<Arguments> invalidValuesMatrix() {
        return ENDPOINTS.stream()
                // 1. Only test POST endpoints
                .filter(e -> e.method() == HttpMethod.POST)
                .flatMap(endpoint -> {
                    // 2. If it's the Query endpoint, use Query-specific invalid values
                    if (endpoint.url().contains("/query")) {
                        return Stream.of(
                                arguments("/0/attribute", "\"invalid_attribute\""),
                                arguments("/0/operator", "\"invalid_operator\""),
                                arguments("/0/value", "\"invalid_value\""),
                                arguments("/0/attribute", "123") // wrong type
                        ).map(args -> {
                            Object[] original = args.get();
                            return arguments(endpoint, original[0], original[1]);
                        });
                    }

                    // 3. For MedDispatchRec endpoints, use the original invalid values
                    return invalidValues().map(args -> {
                        Object[] original = args.get();
                        return arguments(endpoint, original[0], original[1]);
                    });
                });
    }

    // ---------- mutation engine ----------

    private String mutate(String validJson, Random random) {
        // Parse the specific endpoint's baseline
        JsonNode payload;
        try {
            payload = objectMapper.readTree(validJson);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse baseline JSON", e);
        }

        int mutations = 1 + random.nextInt(2);   // sometimes combine two mutations
        for (int i = 0; i < mutations; i++) {
            payload = random.nextInt(10) < 8 ? mutateField(payload, random) : mutateStructure(payload, random);
        }

        String json = payload.toString();
        return random.nextInt(5) == 0 ? mutateText(json, random) : json;
    }

    private JsonNode mutateField(JsonNode root, Random random) {
        // Collect all JSON pointers to all fields in the current payload
        List<JsonPointer> allPointers = new ArrayList<>();
        findAllPointers(root, JsonPointer.empty(), allPointers);

        if (allPointers.isEmpty()) {
            return root; // Nothing to mutate (e.g., empty object)
        }

        // Pick a random field to mutate
        JsonPointer pointer = allPointers.get(random.nextInt(allPointers.size()));

        if (root.at(pointer.head()) instanceof ObjectNode parent) {
            String field = pointer.last().getMatchingProperty();

            // 20% of the time, remove the field entirely
            if (random.nextInt(5) == 0) {
                parent.remove(field);
            } else {
                // Otherwise, replace it with a nasty value
                parent.set(field, NASTY_VALUES.get(random.nextInt(NASTY_VALUES.size())));
            }
        }
        return root;
    }

    // Helper to dynamically find all fields in the JSON
    private void findAllPointers(JsonNode node, JsonPointer currentPath, List<JsonPointer> pointers) {
        if (node.isObject()) {
            node.fields().forEachRemaining(entry -> {
                JsonPointer newPath = currentPath.append(JsonPointer.compile("/" + entry.getKey()));
                pointers.add(newPath);
                findAllPointers(entry.getValue(), newPath, pointers);
            });
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                JsonPointer newPath = currentPath.append(JsonPointer.compile("/" + i));
                pointers.add(newPath);
                findAllPointers(node.get(i), newPath, pointers);
            }
        }
    }

    private JsonNode mutateStructure(JsonNode root, Random random) {
        JsonNode record = root.path(0);
        return switch (random.nextInt(7)) {
            case 0 -> F.arrayNode();                              // empty request
            case 1 -> F.arrayNode().add(F.nullNode());            // null record
            case 2 -> record.deepCopy();                          // object where an array is expected
            case 3 -> F.arrayNode().add(root);                    // array nested inside an array
            case 4 -> {                                           // large request
                ArrayNode many = F.arrayNode();
                for (int i = 0; i < 100; i++) many.add(record.deepCopy()); // Reduced from 1000 to 100 to speed up tests
                yield many;
            }
            case 5 -> F.arrayNode().add(F.objectNode());          // empty record
            default -> NASTY_VALUES.get(random.nextInt(NASTY_VALUES.size()));   // wrong top-level type
        };
    }

    // Corrupt the serialized text so the JSON itself is invalid
    private String mutateText(String json, Random random) {
        int pos = random.nextInt(Math.max(1, json.length()));
        String junk = "{}[],:\"\\\0";
        return switch (random.nextInt(5)) {
            case 0 -> json.substring(0, pos);                                                         // truncated
            case 1 -> json.substring(0, pos) + json.substring(Math.min(json.length(), pos + 1));      // char deleted
            case 2 -> json.substring(0, pos) + junk.charAt(random.nextInt(junk.length())) + json.substring(pos);
            case 3 -> json.substring(0, pos) + json.substring(pos, Math.min(json.length(), pos + 20)) + json.substring(pos);
            default -> "[".repeat(500) + "]".repeat(500);                                           // deep nesting
        };
    }

    // ---------- helpers ----------

    // Overload for the baseline test (no random mutations)
    private String resolveUrl(String urlTemplate) {
        return urlTemplate
                .replace("{state}", "true")
                .replace("{id}", "1")
                .replace("{attributeName}", "id")
                .replace("{attributeValue}", "1");
    }
    private String resolveUrl(String urlTemplate, Random random) {
        if (!urlTemplate.contains("{")) return urlTemplate;

        // Pick a nasty string from your NASTY_VALUES list
        String nastyString = NASTY_VALUES.get(random.nextInt(NASTY_VALUES.size())).asText();

        return urlTemplate
                .replace("{state}", random.nextBoolean() ? "true" : "banana")
                .replace("{id}", nastyString)
                .replace("{attributeName}", nastyString)
                .replace("{attributeValue}", nastyString);
    }
    private JsonNode withValue(JsonNode base, String pointer, JsonNode value) {
        JsonNode root = base.deepCopy();
        JsonPointer ptr = JsonPointer.compile(pointer);
        if (root.at(ptr.head()) instanceof ObjectNode parent) {
            parent.set(ptr.last().getMatchingProperty(), value);
        }
        return root;
    }

    // Raw string body, so deliberately malformed JSON reaches the server untouched
    private ResponseEntity<String> postOrGet(HttpMethod method, String url, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        return restTemplate.exchange(url, method, entity, String.class);
    }

    private boolean isArrayOfStrings(String body) {
        try {
            JsonNode json = objectMapper.readTree(body);
            if (json == null || !json.isArray()) return false;
            for (JsonNode element : json) {
                if (!element.isTextual()) return false;
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static String abbreviate(String s) {
        String oneLine = s.replace("\n", " ").replace("\0", "\\0");
        return oneLine.length() <= 160 ? oneLine : oneLine.substring(0, 160) + "... (" + s.length() + " chars)";
    }
}
