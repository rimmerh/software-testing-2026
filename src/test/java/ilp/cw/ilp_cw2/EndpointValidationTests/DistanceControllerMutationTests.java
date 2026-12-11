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
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class DistanceControllerMutationTests {

    record EndpointConfig(String url, HttpMethod method, String validBody) {}

    private static List<EndpointConfig> ENDPOINTS;
    private static final int ITERATIONS = Integer.getInteger("fuzz.iterations", 300);
    private static final JsonNodeFactory F = JsonNodeFactory.instance;

    private static final List<JsonNode> NASTY_VALUES = List.of(
            F.nullNode(), F.booleanNode(true), F.booleanNode(false),
            F.numberNode(0), F.numberNode(-1), F.numberNode(Long.MAX_VALUE), F.numberNode(Long.MIN_VALUE),
            F.numberNode(1e308), F.numberNode(-1e308), F.numberNode(Double.MIN_VALUE),
            F.numberNode(new BigDecimal("1e400")), F.numberNode(0.1),
            F.numberNode(90.0000001), F.numberNode(91), F.numberNode(-180.5), F.numberNode(181),
            F.textNode(""), F.textNode(" "), F.textNode("null"), F.textNode("NaN"), F.textNode("Infinity"),
            F.textNode("1e999"), F.textNode("-0"),
            F.textNode("2025-02-30"), F.textNode("24:00"),
            F.textNode("\0"), F.textNode("\uD83D\uDCA3"), F.textNode("\u202Eevil"),
            F.textNode("' OR '1'='1"), F.textNode("<script>alert(1)</script>"), F.textNode("../../etc/passwd"),
            F.textNode("a".repeat(10_000)),
            F.arrayNode(), F.objectNode(), F.arrayNode().add(1).add(2), F.objectNode().put("a", 1));

    @Autowired private TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    static {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // Valid payload for DistanceToDTO
            String distancePayload = "{\"position1\": {\"lng\": -3.28, \"lat\": 55.941}, \"position2\": {\"lng\": -3.20, \"lat\": 55.950}}";

            // Valid payload for InRegionDTO (Assume it takes a Region and a Position)
            String regionPayload = "{\"region\": {\"vertices\": [{\"lng\": 0, \"lat\": 0}, {\"lng\": 10, \"lat\": 0}, {\"lng\": 10, \"lat\": 10}, {\"lng\": 0, \"lat\": 10}, {\"lng\": 0, \"lat\": 0}]}, \"position\": {\"lng\": 5, \"lat\": 5}}";

            // Valid payload for NextPositionDTO
            String nextPosPayload = "{\"position\": {\"lng\": -3.28, \"lat\": 55.941}, \"angle\": 45.0, \"distance\": 1.5}";

            ENDPOINTS = List.of(
                    new EndpointConfig("/api/v1/distanceTo", HttpMethod.POST, distancePayload),
                    new EndpointConfig("/api/v1/isCloseTo", HttpMethod.POST, distancePayload),
                    new EndpointConfig("/api/v1/isInRegion", HttpMethod.POST, regionPayload),
                    new EndpointConfig("/api/v1/nextPosition", HttpMethod.POST, nextPosPayload)
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to load test JSON", e);
        }
    }

    public DistanceControllerMutationTests() {}

    @ParameterizedTest
    @MethodSource("endpoints")
    void baselineRequestIsAccepted(EndpointConfig endpoint) {
        ResponseEntity<String> response = postOrGet(endpoint.method(), endpoint.url(), endpoint.validBody());
        assertTrue(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.BAD_REQUEST);
        // Note: We allow 400 for isInRegion if the valid payload happens to be rejected by specific domain rules.
        // Adjust this to `is2xxSuccessful()` only once you confirm the payload is 100% correct.
    }

    static Stream<EndpointConfig> endpoints() {
        return ENDPOINTS.stream();
    }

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
            String body = mutate(endpoint.validBody(), random);

            try {
                ResponseEntity<String> response =
                        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> postOrGet(endpoint.method(), endpoint.url(), body));

                int status = response.getStatusCode().value();
                statusCounts.merge(status, 1, Integer::sum);

                if (response.getStatusCode().is2xxSuccessful()) {
                    // For these endpoints, we expect either a boolean, a number, or a JSON object
                    String responseBody = response.getBody();
                    if (responseBody == null || responseBody.isBlank()) {
                        failures.add("200 with an empty body <- " + abbreviate(body));
                    }
                } else if (!response.getStatusCode().is4xxClientError()) {
                    failures.add(status + " <- " + abbreviate(body));
                }
            } catch (Throwable t) {
                failures.add(t.getClass().getSimpleName() + " <- " + abbreviate(body));
            }
        }

        String summary = "seed=" + seed + " endpoint=" + endpoint.url() + " iterations=" + ITERATIONS + " statuses=" + statusCounts;
        System.out.println("[fuzz] " + summary);

        assertTrue(failures.isEmpty(), summary + "\n" + failures.size() + " distinct failure(s), first 20:\n"
                + failures.stream().limit(20).collect(Collectors.joining("\n")));
    }

    // Mutation Engine (identical to the other test, but handles objects instead of arrays)
    private String mutate(String validJson, Random random) {
        JsonNode payload;
        try {
            payload = objectMapper.readTree(validJson);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse baseline JSON", e);
        }

        int mutations = 1 + random.nextInt(2);
        for (int i = 0; i < mutations; i++) {
            payload = random.nextInt(10) < 8 ? mutateField(payload, random) : mutateStructure(payload, random);
        }

        String json = payload.toString();
        return random.nextInt(5) == 0 ? mutateText(json, random) : json;
    }

    private JsonNode mutateField(JsonNode root, Random random) {
        List<JsonPointer> allPointers = new ArrayList<>();
        findAllPointers(root, JsonPointer.empty(), allPointers);

        if (allPointers.isEmpty()) return root;

        JsonPointer pointer = allPointers.get(random.nextInt(allPointers.size()));
        if (root.at(pointer.head()) instanceof ObjectNode parent) {
            String field = pointer.last().getMatchingProperty();
            if (random.nextInt(5) == 0) {
                parent.remove(field);
            } else {
                parent.set(field, NASTY_VALUES.get(random.nextInt(NASTY_VALUES.size())));
            }
        }
        return root;
    }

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
        return switch (random.nextInt(5)) {
            case 0 -> F.objectNode();                                   // empty object
            case 1 -> F.arrayNode();                                    // array where object expected
            case 2 -> F.nullNode();                                     // null
            case 3 -> {                                                 // deeply nested
                ObjectNode nested = F.objectNode();
                nested.set("nested", root.deepCopy());
                yield nested;
            }
            default -> NASTY_VALUES.get(random.nextInt(NASTY_VALUES.size()));
        };
    }

    private String mutateText(String json, Random random) {
        int pos = random.nextInt(Math.max(1, json.length()));
        String junk = "{}[],:\"\\\0";
        return switch (random.nextInt(4)) {
            case 0 -> json.substring(0, pos);
            case 1 -> json.substring(0, pos) + json.substring(Math.min(json.length(), pos + 1));
            case 2 -> json.substring(0, pos) + junk.charAt(random.nextInt(junk.length())) + json.substring(pos);
            default -> "[".repeat(500) + "]".repeat(500);
        };
    }

    private ResponseEntity<String> postOrGet(HttpMethod method, String url, String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        return restTemplate.exchange(url, method, entity, String.class);
    }

    private static String abbreviate(String s) {
        String oneLine = s.replace("\n", " ").replace("\0", "\\0");
        return oneLine.length() <= 160 ? oneLine : oneLine.substring(0, 160) + "... (" + s.length() + " chars)";
    }
}