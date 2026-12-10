package ilp.cw.ilp_cw2.SystemTests;
import com.fasterxml.jackson.databind.JsonNode;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveDistanceToTests {

    @Autowired
    private TestRestTemplate rest;
    private static final String ENDPOINT = "/api/v1/distanceTo";
    private static final long SEED = 987654321L;
    // distanceTo rounds to 10 significant digits; allow a hair more for JSON round-trip
    private static final MathContext MC = new MathContext(10);
    private static final BigDecimal TOL = BigDecimal.valueOf(1e-9);

    // ---------- Random pair generation ----------

    static Stream<Arguments> randomDistancePairs() {
        Random rnd = new Random(SEED);
        Stream.Builder<Arguments> builder = Stream.builder();

        for (int i = 0; i < 100; i++) {
            BigDecimal baseLng = BigDecimal.valueOf(-180 + rnd.nextDouble() * 360);
            BigDecimal baseLat = BigDecimal.valueOf(-90 + rnd.nextDouble() * 180);
            Position a = new Position(baseLng, baseLat);

            // Spread distances across small / medium / large separations
            double magnitude;
            String label;
            int bucket = i % 3;
            if (bucket == 0) {
                magnitude = rnd.nextDouble() * 0.001;          // tiny
                label = "small";
            } else if (bucket == 1) {
                magnitude = rnd.nextDouble() * 1.0;            // ~degree scale
                label = "medium";
            } else {
                magnitude = 1.0 + rnd.nextDouble() * 50.0;     // large
                label = "large";
            }

            double angle = rnd.nextDouble() * 360;
            Position b = a.nextPosition(angle, BigDecimal.valueOf(magnitude));

            // Oracle: internal method
            BigDecimal expected = a.distanceTo(b);

            builder.add(Arguments.of(
                    a, b, expected, label,
                    fmt(a), fmt(b)));
        }
        return builder.build();
    }

    private static String fmt(Position p) {
        return "(" + p.getLng().stripTrailingZeros().toPlainString()
                + "," + p.getLat().stripTrailingZeros().toPlainString() + ")";
    }

    // ---------- Endpoint call ----------

    private BigDecimal callEndpoint(Position a, Position b) {
        var body = new DistanceToDTO(a, b);
        ResponseEntity<JsonNode> resp =
                rest.postForEntity(ENDPOINT, body, JsonNode.class);

        assertEquals(HttpStatus.OK, resp.getStatusCode(),
                () -> "endpoint returned " + resp.getStatusCode() + " body=" + resp.getBody());

        JsonNode node = resp.getBody();
        assertNotNull(node, "endpoint should return a body");

        BigDecimal dist = new BigDecimal(String.valueOf(node));
        assertNotNull(dist, () -> "expected 'distance' field, got: " + node);
        return dist;
    }

    // ---------- The test ----------

    @ParameterizedTest(name = "[{index}] {3} — a={4} b={5}")
    @MethodSource("randomDistancePairs")
    void endpointMatchesInternalDistanceTo(Position a, Position b, BigDecimal expected, String label, String aStr, String bStr) {

        BigDecimal actual = callEndpoint(a, b);

        BigDecimal diff = actual.subtract(expected, MC).abs();
        assertTrue(diff.compareTo(TOL) <= 0,
                () -> "seed=" + SEED + " label=" + label
                        + " a=" + aStr + " b=" + bStr
                        + " expected=" + expected + " actual=" + actual
                        + " diff=" + diff);
    }

    // ---------- Coverage guard ----------

    @Test
    void randomSetCoversDistanceBuckets() {
        var all = randomDistancePairs().toList();
        assertTrue(all.size() >= 90, "expected ~100 pairs");
        // every bucket present (generator guarantees 3 buckets)
        long distinctLabels = all.stream()
                .map(a -> (String) a.get()[3])
                .distinct().count();
        assertEquals(3, distinctLabels, "expected small/medium/large buckets");
    }

    // ---------- Fixed edge cases ----------

    static Stream<Arguments> fixedCases() {
        Position origin = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position oneOne = new Position(BigDecimal.ONE, BigDecimal.ONE);
        // 3-4-5 triangle: (0,0) to (3,4) = 5
        Position threeFour = new Position(BigDecimal.valueOf(3), BigDecimal.valueOf(4));

        return Stream.of(
                Arguments.of(origin, origin,           "identical",         fmt(origin), fmt(origin)),
                Arguments.of(origin, new Position(BigDecimal.ONE, BigDecimal.ZERO),
                        "one degree lng",    fmt(origin), "(1,0)"),
                Arguments.of(origin, threeFour,        "3-4-5 triangle=5",  fmt(origin), fmt(threeFour)),
                Arguments.of(origin, oneOne,           "1-1 = sqrt(2)",     fmt(origin), fmt(oneOne))
        );
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fixedCases")
    void fixedCasesMatch(Position a, Position b, String label, String aStr, String bStr) {
        BigDecimal expected = a.distanceTo(b);
        BigDecimal actual = callEndpoint(a, b);
        BigDecimal diff = actual.subtract(expected, MC).abs();
        assertTrue(diff.compareTo(TOL) <= 0,
                () -> label + " a=" + aStr + " b=" + bStr
                        + " expected=" + expected + " actual=" + actual);
    }
}