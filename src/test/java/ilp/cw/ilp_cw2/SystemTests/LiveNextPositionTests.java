package ilp.cw.ilp_cw2.SystemTests;
import ilp.cw.ilp_cw2.*;
import com.fasterxml.jackson.databind.JsonNode;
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
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveNextPositionTests {

    @Autowired
    private TestRestTemplate rest;
    private static final String ENDPOINT = "/api/v1/nextPosition";
    private static final String[] COMPASS_LABELS = {
        "N", "NNE", "NE", "ENE",
        "E", "ESE", "SE", "SSE",
        "S", "SSW", "SW", "WSW",
        "W", "WNW", "NW", "NNW"
    };
    private static final long SEED = 246813579L;
    // nextPosition sets scale 14 then strips; compare well within that
    private static final BigDecimal TOL = BigDecimal.valueOf(1e-12);

    // ---------- Random generation ----------

    record Case(Position start, double angle, BigDecimal distance, Position expected,
                String label, String startStr) {}

    static Stream<Arguments> randomNextPositionCases() {
        Random rnd = new Random(SEED);
        Stream.Builder<Arguments> builder = Stream.builder();

        for (int i = 0; i < 200; i++) {
            // Keep start well inside valid bounds so a large step can't push
            // the expected result out of [-180,180]/[-90,90] and cause a 400.
            BigDecimal baseLng = BigDecimal.valueOf(-170 + rnd.nextDouble() * 340);
            BigDecimal baseLat = BigDecimal.valueOf(-80 + rnd.nextDouble() * 160);
            Position start = new Position(baseLng, baseLat);

            // Angle: full circle, but every 8th case is a cardinal direction
            // so sign errors in cos/sin are caught deterministically-ish.
            double angle;
            String angleLabel;
            int cardinal = i % 16;
            if (i < 160) {
                // Guarantees 10 values per point
                angle = cardinal * 22.5;
                angleLabel = COMPASS_LABELS[cardinal];
            } else {
                // Last 40 iterations are fully random
                angle = rnd.nextDouble() * 360;
                angleLabel = "rnd";
            }

            // Oracle
            Position expected = start.nextPosition(angle);

            builder.add(Arguments.of(
                    start, angle, expected,
                    angleLabel,
                    fmt(start)));
        }
        return builder.build();
    }

    private static String fmt(Position p) {
        return "(" + p.getLng().stripTrailingZeros().toPlainString()
                + "," + p.getLat().stripTrailingZeros().toPlainString() + ")";
    }

    // ---------- Endpoint call ----------

    private Position callEndpoint(Position start, double angle) {
        // Adjust DTO/URL to match your controller. If the endpoint takes
        // the angle/distance as query params instead, switch to getForEntity.
        var body = new NextPositionDTO();
        body.setAngle(angle);
        body.setStart(start);
        ResponseEntity<JsonNode> resp = rest.postForEntity(ENDPOINT, body, JsonNode.class);
        assertEquals(HttpStatus.OK, resp.getStatusCode(), () -> "endpoint returned " + resp.getStatusCode() + " body=" + resp.getBody());

        JsonNode node = resp.getBody();
        assertNotNull(node, "endpoint should return a body");

        JsonNode lngNode = node.get("lng");
        JsonNode latNode = node.get("lat");

        assertNotNull(lngNode, () -> "missing 'lng' field in " + node);
        assertNotNull(latNode, () -> "missing 'lat' field in " + node);

        // asText() handles both {"lng": 1.23} and {"lng": "1.23"}
        BigDecimal lng = new BigDecimal(lngNode.asText().trim());
        BigDecimal lat = new BigDecimal(latNode.asText().trim());

        return new Position(lng, lat);
    }

    // ---------- The test ----------

    @ParameterizedTest(name = "[{index}] {3} — start={4} angle={1}")
    @MethodSource("randomNextPositionCases")
    void endpointMatchesInternalNextPosition(Position start, double angle, Position expected, String label, String startStr) {

        Position actual = callEndpoint(start, angle);

        BigDecimal dLng = actual.getLng().subtract(expected.getLng()).abs();
        BigDecimal dLat = actual.getLat().subtract(expected.getLat()).abs();

        assertTrue(dLng.compareTo(TOL) <= 0 && dLat.compareTo(TOL) <= 0,
                () -> "seed=" + SEED + " label=" + label
                        + " start=" + startStr
                        + " angle=" + angle
                        + " expected=(" + fmt(expected) + ")"
                        + " actual=" + fmt(actual)
                        + " dLng=" + dLng + " dLat=" + dLat);
    }

    // ---------- Coverage guard ----------

    @Test
    void randomSetCoversCardinalAngles() {
        var all = randomNextPositionCases().toList();
        long distinctCompassPoints = all.stream()
                .map(a -> (String) a.get()[3]) // The label
                .filter(lbl -> !lbl.startsWith("rnd"))
                .distinct()
                .count();

        assertEquals(16, distinctCompassPoints, "should cover all 16 compass points");
    }
}