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
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveDroneQueryTests {
    private static final String API = "/api/v1";
    private static final String DRONES_WITH_COOLING = API + "/dronesWithCooling/{state}";
    private static final String DRONE_DETAILS = API + "/droneDetails/{id}";
    private static final String QUERY_AS_PATH = API + "/queryAsPath/{attributeName}/{attributeValue}";
    private static final String QUERY = API + "/query";
    private static final String QUERY_AVAILABLE_DRONES = API + "/queryAvailableDrones";
    private static final String TEST_JSON = "src/main/java/ilp/cw/ilp_cw2/testJson/";

    @Autowired private TestRestTemplate restTemplate;

    private record AvailabilityWindow(DayOfWeek day, LocalTime from, LocalTime until) {}

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final List<Drone> drones;
    private final Map<String, Drone> dronesById;
    private final List<JsonNode> medDispatchRecs = new ArrayList<>();                          // raw medDispatchRec.json
    private final Map<String, List<AvailabilityWindow>> availability = new HashMap<>();
    public LiveDroneQueryTests() throws IOException {
        DroneDTO[] droneDTOs = objectMapper.readValue(Paths.get(TEST_JSON + "drones.json").toFile(),
                new TypeReference<List<DroneDTO>>() {
                }).toArray(DroneDTO[]::new);
        drones = Arrays.stream(droneDTOs).map(Drone::new).toList();
        dronesById = drones.stream().collect(Collectors.toMap(Drone::getId, d -> d));

        objectMapper.readTree(Paths.get(TEST_JSON + "medDispatchRec.json").toFile())
                .forEach(medDispatchRecs::add);

        for (JsonNode servicePoint : objectMapper.readTree(Paths.get(TEST_JSON + "servicePointDrones.json").toFile())) {
            for (JsonNode drone : servicePoint.get("drones")) {
                for (JsonNode window : drone.get("availability")) {
                    availability.computeIfAbsent(drone.get("id").asText(), id -> new ArrayList<>())
                            .add(new AvailabilityWindow(
                                    DayOfWeek.valueOf(window.get("dayOfWeek").asText()),
                                    LocalTime.parse(window.get("from").asText()),
                                    LocalTime.parse(window.get("until").asText())));
                }
            }
        }
    }

    private static Set<String> droneIds(JsonNode array) {
        assertNotNull(array);
        assertTrue(array.isArray(), "Expected a JSON array but got: " + array);
        Set<String> ids = new HashSet<>();
        array.forEach(node -> ids.add(node.get("id").asText()));
        return ids;
    }

    private static Set<String> asSet(String[] body) {
        assertNotNull(body);
        return new HashSet<>(Arrays.asList(body));
    }

    private Set<String> expectedIds(Query... queries) {
        Predicate<Drone> all = Arrays.stream(queries)
                .map(Query::getPredicate)
                .reduce(d -> true, Predicate::and);
        return drones.stream().filter(all).map(Drone::getId).collect(Collectors.toSet());
    }

    private JsonNode toJson(Object value) throws JsonProcessingException {
        return objectMapper.readTree(objectMapper.writeValueAsString(value));
    } private Set<String> queryAvailableDrones(List<JsonNode> dispatches) {
        ArrayNode request = objectMapper.createArrayNode().addAll(dispatches);
        ResponseEntity<String[]> response =
                restTemplate.postForEntity(QUERY_AVAILABLE_DRONES, request, String[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        return asSet(response.getBody());
    }

    private Optional<String> whyUnsuitable(Drone drone, List<JsonNode> dispatches) {
        double totalCapacity = dispatches.stream()
                .mapToDouble(d -> d.path("requirements").path("capacity").asDouble(0)).sum();
        boolean needsCooling = dispatches.stream()
                .anyMatch(d -> d.path("requirements").path("cooling").asBoolean(false));
        boolean needsHeating = dispatches.stream()
                .anyMatch(d -> d.path("requirements").path("heating").asBoolean(false));

        // Assumes Drone exposes getCapacity() / getCooling() / getHeating()
        if (drone.getCapacity() < totalCapacity) {
            return Optional.of("its capacity " + drone.getCapacity() + " is below the total required " + totalCapacity);
        }
        if (needsCooling && !Boolean.TRUE.equals(drone.getCooling())) {
            return Optional.of("a dispatch needs cooling and it has none");
        }
        if (needsHeating && !Boolean.TRUE.equals(drone.getHeating())) {
            return Optional.of("a dispatch needs heating and it has none");
        }
        for (JsonNode dispatch : dispatches) {
            LocalDate date = LocalDate.parse(dispatch.get("date").asText());
            LocalTime time = LocalTime.parse(dispatch.get("time").asText());
            if (!isAvailable(drone.getId(), date, time)) {
                return Optional.of("it is not available on " + date + " (" + date.getDayOfWeek() + ") at " + time);
            }
        }
        return Optional.empty();
    }

    // Window bounds are inclusive
    private boolean isAvailable(String droneId, LocalDate date, LocalTime time) {
        return availability.getOrDefault(droneId, List.of()).stream()
                .anyMatch(w -> w.day() == date.getDayOfWeek()
                        && !time.isBefore(w.from())
                        && !time.isAfter(w.until()));
    }

    @ParameterizedTest(name = "Cooling: {0}")
    @ValueSource(booleans = {true, false})
    void testDronesWithCooling(boolean cooling) {
        ResponseEntity<String[]> response =
                restTemplate.getForEntity(DRONES_WITH_COOLING, String[].class, cooling);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        Set<String> returnedIds = asSet(response.getBody());

        // Nothing returned that we don't know about
        Set<String> knownIds = drones.stream().map(Drone::getId).collect(Collectors.toSet());
        assertTrue(knownIds.containsAll(returnedIds), "Response contains drones not in drones.json");

        // Returned drones have the requested cooling value, and every other drone does not
        for (Drone drone : drones) {
            assertEquals(drone.getCooling() == cooling, returnedIds.contains(drone.getId()),
                    "Drone " + drone.getId() + " (cooling=" + drone.getCooling() + ") queried with cooling=" + cooling);
        }
    }

    @Test
    void testDronesWithCoolingInvalidState() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(DRONES_WITH_COOLING, String.class, "banana");
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testDroneDetails() throws JsonProcessingException {
        for (Drone expected : drones) {
            ResponseEntity<JsonNode> response =
                    restTemplate.getForEntity(DRONE_DETAILS, JsonNode.class, expected.getId());

            assertEquals(HttpStatus.OK, response.getStatusCode(), "Status for drone " + expected.getId());
            assertEquals(toJson(expected), response.getBody(), "Details differ for drone " + expected.getId());
        }
    }

    @Test
    void testDroneDetailsUnknownId() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(DRONE_DETAILS, String.class, "999");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvFileSource (resources = "/droneQuerySingle.csv", numLinesToSkip = 1)
    void testQueryAsPath(String attributeName, String attributeValue) {
        ResponseEntity<String[]> response = restTemplate.getForEntity(
                QUERY_AS_PATH, String[].class, attributeName, attributeValue);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(expectedIds(new Query(attributeName, "=", attributeValue)), asSet(response.getBody()));
    }

    @ParameterizedTest(name = "{0} {1} {2} AND {3} {4} {5}")
    @CsvFileSource(resources = "/droneQueryPairwise.csv", numLinesToSkip = 1)
    void testQueryPairwise(String attr1, String op1, String val1, String attr2, String op2, String val2) {
        Query[] request = { new Query(attr1, op1, val1), new Query(attr2, op2, val2) };

        ResponseEntity<String[]> response = restTemplate.postForEntity(QUERY, request, String[].class);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        assertEquals(expectedIds(request), asSet(response.getBody()));
    }

    @ParameterizedTest(name = "first {0} dispatch(es)")
    @ValueSource(ints = {1, 2, 3, 4})
    void testQueryAvailableDronesReturnsOnlySuitableDrones(int recordCount) {
        List<JsonNode> dispatches = medDispatchRecs.subList(0, recordCount);

        for (String id : queryAvailableDrones(dispatches)) {
            Drone drone = dronesById.get(id);
            assertNotNull(drone, "Unknown drone returned: " + id);

            Optional<String> problem = whyUnsuitable(drone, dispatches);
            assertTrue(problem.isEmpty(), "Drone " + id + " was returned but " + problem.orElse(""));
        }
    }

    @ParameterizedTest(name = "first {0} dispatch(es)")
    @ValueSource(ints = {1, 2})
    void testQueryAvailableDronesReturnsAllSuitableDrones(int recordCount) {
        List<JsonNode> dispatches = medDispatchRecs.subList(0, recordCount);

        Set<String> expected = drones.stream()
                .filter(d -> whyUnsuitable(d, dispatches).isEmpty())
                .map(Drone::getId)
                .collect(Collectors.toSet());

        assertFalse(expected.isEmpty(), "Test data has no suitable drones, so this test proves nothing");
        assertEquals(expected, queryAvailableDrones(dispatches));
    }
}
