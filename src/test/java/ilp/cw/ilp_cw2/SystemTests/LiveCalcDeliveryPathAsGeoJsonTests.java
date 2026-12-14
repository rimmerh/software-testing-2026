package ilp.cw.ilp_cw2.SystemTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)

public class LiveCalcDeliveryPathAsGeoJsonTests {
    private static final String ENDPOINT = "/api/v1/calcDeliveryPathAsGeoJson";
    private static final String TEST_JSON = "src/test/resources/testJson/";

    @Autowired private TestRestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final MedDispatchRecDTO[] medDispatchRecs;

    public LiveCalcDeliveryPathAsGeoJsonTests() throws IOException {
        medDispatchRecs = objectMapper.readValue(Paths.get(TEST_JSON + "medDispatchRec.json").toFile(),
                new TypeReference<List<MedDispatchRecDTO>>() {}).toArray(MedDispatchRecDTO[]::new);
    }

    // Real HTTP call; the response is read as raw JSON, so this checks the actual wire format
    private JsonNode postGeoJson(MedDispatchRecDTO[] request) {
        ResponseEntity<JsonNode> response = restTemplate.postForEntity(ENDPOINT, request, JsonNode.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        return response.getBody();
    }

    private void assertIsLineStringFeature(JsonNode geoJson) {
        assertEquals("Feature", geoJson.get("type").asText());
        assertTrue(geoJson.get("properties").isObject());
        assertEquals(0, geoJson.get("properties").size());

        assertTrue(geoJson.has("geometry"));
        assertEquals("LineString", geoJson.get("geometry").get("type").asText());
        assertTrue(geoJson.get("geometry").get("coordinates").isArray());
    }

    @Test
    void deliveryTest() {
        JsonNode geoJson = postGeoJson(Arrays.stream(medDispatchRecs).limit(1).toArray(MedDispatchRecDTO[]::new));

        assertIsLineStringFeature(geoJson);

        JsonNode coordinates = geoJson.get("geometry").get("coordinates");
        assertFalse(coordinates.isEmpty());
        // each coordinate is a [lng, lat] pair of numbers
        coordinates.forEach(c -> {
            assertEquals(2, c.size());
            assertTrue(c.get(0).isNumber());
            assertTrue(c.get(1).isNumber());
        });
    }

    @Test
    void emptyDeliveryTest() {
        JsonNode geoJson = postGeoJson(medDispatchRecs);   // all records: no single drone can serve them

        assertIsLineStringFeature(geoJson);
        assertEquals(0, geoJson.get("geometry").get("coordinates").size());
    }

    @Test
    void pipelineCheck() {
        assert(false);
    }
}
