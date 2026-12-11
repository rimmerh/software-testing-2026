package ilp.cw.ilp_cw2.SystemTests;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveCalcDeliveryPathTests {
    private static final String ENDPOINT = "/api/v1/calcDeliveryPath";
    private static final String TEST_JSON = "src/test/resources/testJson/";
    private static final long MAX_SEARCH_TIME_MS = 30000; // 30 seconds

    @Autowired private TestRestTemplate restTemplate;
    @Autowired private DroneManager droneManager;   // same instance the running app uses
    private long startTime;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final Mapper mapper = new Mapper();
    private final MedDispatchRecDTO[] medDispatchRecs;
    private final MedDispatchRecDTO[] multiDroneMedDispatchRecs;
    private final MedDispatchRecDTO[] impossibleMedDispatchRecs;

    public LiveCalcDeliveryPathTests() throws IOException {
        medDispatchRecs = loadMDRs("medDispatchRec.json");
        multiDroneMedDispatchRecs = loadMDRs("multiDroneDeliveryMDR.json");
        impossibleMedDispatchRecs = loadMDRs("impossibleMDR.json");
    }
    private Drone[] loadDrones(String fileName) throws IOException {
        return objectMapper.readValue(Paths.get(TEST_JSON + fileName).toFile(),
                        new TypeReference<List<DroneDTO>>() {})
                .stream().map(Drone::new)
                .toArray(Drone[]::new);
    }
    private MedDispatchRecDTO[] loadMDRs(String fileName) throws IOException {
        return objectMapper.readValue(Paths.get(TEST_JSON + fileName).toFile(),
                new TypeReference<List<MedDispatchRecDTO>>() {}).toArray(MedDispatchRecDTO[]::new);
    }

    private MedDispatchRecDTO[] load(String fileName) throws IOException {
        return objectMapper.readValue(Paths.get(TEST_JSON + fileName).toFile(),
                new TypeReference<List<MedDispatchRecDTO>>() {}).toArray(MedDispatchRecDTO[]::new);
    }

    // Single place that performs the real HTTP call
    private DeliveryPathDTO calcDeliveryPath(MedDispatchRecDTO[] request) {
        ResponseEntity<DeliveryPathDTO> response = restTemplate.postForEntity(ENDPOINT, request, DeliveryPathDTO.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        return response.getBody();
    }
    @BeforeEach
    void startTimer()
    {
        startTime = System.nanoTime();
    }

    @Test
    void singleDeliveryTest() {
        MedDispatchRecDTO[] request = Arrays.stream(medDispatchRecs).limit(1).toArray(MedDispatchRecDTO[]::new);
        DeliveryPathDTO response = calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());
        assertTrue(validateDelivery(response, medDispatchRecs));
    }

    @Test
    void multiDeliveryTest() {
        MedDispatchRecDTO[] body = Arrays.stream(medDispatchRecs).limit(3).toArray(MedDispatchRecDTO[]::new);
        ResponseEntity<String> response = restTemplate.postForEntity(ENDPOINT, body, String.class);
        if (response.getStatusCode() != HttpStatus.OK) {
            System.out.println("Endpoint failed with status " + response.getStatusCode() + ": " + response.getBody());
            fail("Expected 200 OK, but got: " + response.getStatusCode() + " - " + response.getBody());
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            DeliveryPathDTO dto = mapper.readValue(response.getBody(), DeliveryPathDTO.class);
            assertTrue(validateDeliveryExecutionTime());
            assertTrue(validateDelivery(dto, medDispatchRecs));
        } catch (JsonProcessingException e) {
            fail("Failed to parse successful response into DeliveryPathDTO: " + e.getMessage());
        }
    }

    @Test
    void multipleDroneDeliveryTest() {
        MedDispatchRecDTO[] request = Arrays.stream(multiDroneMedDispatchRecs).toArray(MedDispatchRecDTO[]::new);
        DeliveryPathDTO response = calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());
        assertTrue(validateDelivery(response, multiDroneMedDispatchRecs));
    }

    @Test
    void noDronesAvailableTest() {
        MedDispatchRecDTO[] impossibleRequest = Arrays.stream(impossibleMedDispatchRecs).toArray(MedDispatchRecDTO[]::new);

        DeliveryPathDTO result = calcDeliveryPath(impossibleRequest);   // one call, not three
        assertTrue(validateDeliveryExecutionTime());
        assertEquals(0, result.getTotalCost());
        assertEquals(0, result.getTotalMoves());
        assertEquals(0, result.getDronePaths().length);
    }

    @Test
    void restrictedAreaTest() throws IOException {
        MedDispatchRecDTO[] request = load("acrossRestrictedArea.json");
        DeliveryPathDTO result = calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());

        assertTrue(validateDelivery(result, request));
        assertTrue(Arrays.stream(result.getDronePaths())
                .allMatch(dp -> Arrays.stream(dp.getDeliveries())
                        .allMatch(dfp -> Arrays.stream(dfp.getFlightPath())
                                .allMatch(p -> droneManager.getRestrictedAreas().stream()
                                        .noneMatch(r -> r.containsPosition(p))))));
    }

    private boolean validateDelivery(DeliveryPathDTO dto, MedDispatchRecDTO[] mdrs) {
        DronePath[] dronePaths = dto.getDronePaths();

        for (DronePath dp : dronePaths) {
            Drone drone = droneManager.getDrones().stream()
                    .filter(d -> d.getId().equals(dp.getDroneId()))
                    .toList()
                    .getFirst();

            Position servicePoint = droneManager.getServicePointForDrone(drone);

            List<Position> deliveryPositions = Arrays.stream(mdrs)
                    .map(MedDispatchRec::new)
                    .map(MedDispatchRec::getDeliveryPosition).toList();

            for (DeliveryFlightPath dfp : dp.getDeliveries()) {
                List<Position> flightPathAsList = Arrays.stream(dfp.getFlightPath()).toList();

                boolean startCheck = startCheck(flightPathAsList, deliveryPositions, servicePoint);
                boolean endCheck = endCheck(flightPathAsList, deliveryPositions, servicePoint);
                boolean hoverCheck = hoverCheck(flightPathAsList, deliveryPositions, servicePoint);
                boolean legalFlightPathCheck = legalFlightPath(flightPathAsList);

                if (!(startCheck && endCheck && hoverCheck && legalFlightPathCheck)) {
                    return false;
                }
            }
        }
        return true;
    }
    private boolean validateDeliveryExecutionTime()
    {
        long endTime = System.nanoTime();
        long execTimeMs = (endTime - startTime) / 1000000;
        return (execTimeMs <= MAX_SEARCH_TIME_MS);
    }

    // Does every flightPath start at either the service point or a previous delivery location?
    private boolean startCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint) {
        return flightPathAsList.getFirst().isCloseTo(servicePoint)
                || deliveryPositions.stream().anyMatch(p -> p.isCloseTo(flightPathAsList.getFirst()));
    }

    // Does every flightPath end at either a delivery location or a servicePoint?
    private boolean endCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint) {
        return flightPathAsList.getLast().isCloseTo(servicePoint)
                || deliveryPositions.stream().anyMatch(p -> p.isCloseTo(flightPathAsList.getLast()));
    }

    private static boolean samePoint(Position a, Position b) {
        // compareTo, not equals: BigDecimal.equals treats -3.28 and -3.280 as different
        return a.getLng().compareTo(b.getLng()) == 0
                && a.getLat().compareTo(b.getLat()) == 0;
    }

    // Does every flight path hover at a delivery location, unless it's the final flight?
    private boolean hoverCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint) {
        Position[] repeats = IntStream.range(1, flightPathAsList.size())
                .filter(i -> samePoint(flightPathAsList.get(i),(flightPathAsList.get(i - 1))))
                .mapToObj(flightPathAsList::get)
                .toArray(Position[]::new);

        return flightPathAsList.getLast().isCloseTo(servicePoint)
                || (repeats.length == 1 && deliveryPositions.stream().anyMatch(p -> p.matches(repeats[0])));
    }
    private boolean legalFlightPath(List<Position> flightPathAsList)
    {
        return flightPathAsList.stream()
                .allMatch(p-> droneManager.getRestrictedAreas()
                        .stream()
                        .noneMatch(r -> r.containsPosition(p)));
    }
}
