package ilp.cw.ilp_cw2.SystemTests;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveCloseToTests {

    // Random values from within a fairly low range of each other
    // Confirm that positive results also align with results from internal methods

    // Also have some fixed values that we're testing for explicitly

    @Autowired
    private TestRestTemplate rest;

    private static final String ENDPOINT = "/api/v1/isCloseTo";
    private static final BigDecimal BOUNDARY = BigDecimal.valueOf(0.00015);
    private static final long SEED = 123456789L;   // logged on failure

    // ---------- Random pair generation ----------

    /** A pair of positions plus the expected answer computed independently. */
    record Pair(Position a, Position b, boolean expected, String label) {}

    /**
     * Generate pairs deliberately biased around the closeBoundary so both
     * branches (true/false) are exercised, rather than uniform random noise.
     */
    static Stream<Arguments> randomCloseToPairs() {
        Random rnd = new Random(SEED);
        Stream.Builder<Arguments> builder = Stream.builder();

        for (int i = 0; i < 100; i++) {
            // Random base position within valid lat/lng bounds
            BigDecimal baseLng = BigDecimal.valueOf(-180 + rnd.nextDouble() * 360);
            BigDecimal baseLat = BigDecimal.valueOf(-90 + rnd.nextDouble() * 180);
            Position base = new Position(baseLng, baseLat);

            // Pick a distance factor: ~half inside boundary, ~half outside
            double factor;
            String label;
            if (i % 2 == 0) {
                // inside: 0.1x to 0.95x of boundary
                factor = 0.1 + rnd.nextDouble() * 0.85;
                label = "inside";
            } else {
                // outside: 1.05x to 3x of boundary
                factor = 1.05 + rnd.nextDouble() * 1.95;
                label = "outside";
            }
            BigDecimal dist = BOUNDARY.multiply(BigDecimal.valueOf(factor));

            // Random bearing, then nextPosition to land on a ring of that distance
            double angle = rnd.nextDouble() * 360;
            Position other = base.nextPosition(angle, dist);

            // Independent oracle: the domain method itself (not the endpoint)
            boolean expected = base.isCloseTo(other);
            builder.add(Arguments.of(base, other, expected, label + " factor=" + factor));
        }
        return builder.build();
    }

    // ---------- The endpoint call ----------

    private boolean callEndpoint(Position a, Position b) {
        // Adjust DTO/URL to match your controller's actual contract
        var body = new DistanceToDTO(a, b);
        ResponseEntity<Boolean> resp =
                rest.postForEntity(ENDPOINT, body, Boolean.class);

        assertEquals(HttpStatus.OK, resp.getStatusCode(), "endpoint should return 200");
        assertNotNull(resp.getBody(), "endpoint should return a body");

        return resp.getBody();
    }

    // ---------- The test ----------

    @ParameterizedTest(name = "[{index}] {3} — a={0} b={1}")
    @MethodSource("randomCloseToPairs")
    void endpointMatchesInternalIsCloseTo(Position a, Position b, boolean expected, String label) {
        boolean actual = callEndpoint(a, b);

        assertEquals(expected, actual,
                () -> "seed=" + SEED + " label=" + label +
                        " a=" + a.getLng() + "," + a.getLat() +
                        " b=" + b.getLng() + "," + b.getLat());
    }

    // ---------- Coverage guard: both branches actually exercised ----------

    @Test
    void randomSetCoversBothBranches() {
        var args = randomCloseToPairs().toList();
        long trueCount  = args.stream().filter(a -> (boolean) a.get()[2]).count();
        long falseCount = args.size() - trueCount;
        assertTrue(trueCount > 0,  "no 'close' pairs generated");
        assertTrue(falseCount > 0, "no 'not close' pairs generated");
    }

    // ---------- Explicit boundary/edge cases (complement the random ones) ----------

    static Stream<Arguments> fixedEdgeCases() {
        BigDecimal d = BOUNDARY;
        Position origin = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        return Stream.of(
                Arguments.of(origin, origin, true, "identical"),
                Arguments.of(origin, origin.nextPosition(0,   d.multiply(BigDecimal.valueOf(0.5))), true,  "half-boundary"),
                Arguments.of(origin, origin.nextPosition(90,  d.multiply(BigDecimal.valueOf(0.99))), true, "just-inside"),
                Arguments.of(origin, origin.nextPosition(180, d.multiply(BigDecimal.valueOf(1.01))), false, "just-outside"),
                Arguments.of(origin, origin.nextPosition(270, d.multiply(BigDecimal.valueOf(2))), false, "well-outside")
        );
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("fixedEdgeCases")
    void fixedCases(Position a, Position b, boolean expected, String label) {
        assertEquals(expected, a.isCloseTo(b), label);
        assertEquals(expected, callEndpoint(a, b), "endpoint: " + label);
    }
}