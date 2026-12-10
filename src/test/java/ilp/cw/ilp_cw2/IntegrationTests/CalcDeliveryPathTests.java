package ilp.cw.ilp_cw2.IntegrationTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

public class CalcDeliveryPathTests {
    private static final String ENDPOINT = "/api/v1/calcDeliveryPath";
    private static final String TEST_JSON = "src/main/java/ilp/cw/ilp_cw2/testJson/";
    private static final long MAX_SEARCH_TIME_MS = 30000; // 30 seconds
    private static DroneManager droneManager;
    private long startTime;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    private final Mapper mapper = new Mapper();
    private final List<Drone> drones;
    private final MedDispatchRecDTO[] medDispatchRecs;
    private final MedDispatchRecDTO[] multiDroneMedDispatchRecs;

    public CalcDeliveryPathTests() throws IOException {
        drones = Arrays.stream(loadDrones("drones.json")).toList();
        medDispatchRecs = loadMDRs("medDispatchRec.json");
        multiDroneMedDispatchRecs = loadMDRs("multiDroneDeliveryMDR.json");

        droneManager = new DroneManager();
        droneManager.setDrones(drones);
        droneManager.setServicePoints(objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/servicePoints.json").toFile(), new TypeReference<List<ServicePointDTO>>() {})
                .stream().map(ServicePoint::new).toList());
        droneManager.setServicePointDrones(objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/servicePointDrones.json").toFile(), new TypeReference<List<ServicePointDrones>>() {})
                .toArray(ServicePointDrones[]::new));
        droneManager.setRestrictedAreas(objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/restrictedAreas.json").toFile(), new TypeReference<List<RestrictedAreaDTO>>() {})
                .stream().map(Region::new).toList());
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
    @BeforeEach
    void startTimer()
    {
        startTime = System.nanoTime();
    }

    @ParameterizedTest(name = "MDR: {0}")
    @ValueSource(strings = {"1", "2", "3", "4"})
    void singleDeliveryTest(String iteration) {
        MedDispatchRec[] request = Arrays.stream(medDispatchRecs)
                .filter(mdr -> mdr.getId().equals(iteration))
                .map(MedDispatchRec::new)
                .toArray(MedDispatchRec[]::new);
        DeliveryPathDTO response = droneManager.calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());
        assertTrue(validateDelivery(response, medDispatchRecs));
    }

    @Test
    void multiDeliveryTest() {
        MedDispatchRec[] request = Arrays.stream(medDispatchRecs).limit(3)
                .map(MedDispatchRec::new)
                .toArray(MedDispatchRec[]::new);
        DeliveryPathDTO response = droneManager.calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());
        assertTrue(validateDelivery(response, medDispatchRecs));
    }

    @Test
    void multipleDroneDeliveryTest() {
        MedDispatchRec[] request = Arrays.stream(multiDroneMedDispatchRecs)
                .map(MedDispatchRec::new)
                .toArray(MedDispatchRec[]::new);
        DeliveryPathDTO response = droneManager.calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());
        assertTrue(validateDelivery(response, multiDroneMedDispatchRecs));
    }

    @Test
    void noDronesAvailableTest() {
        MedDispatchRecDTO[] impossibleRequestDTO = {
                new MedDispatchRecDTO("1", LocalDate.parse("2025-01-01"), LocalTime.parse("12:00"),
                        new Requirement(), new Position(0, 0))
        };
        MedDispatchRec[] impossibleRequest = Arrays.stream(impossibleRequestDTO).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        DeliveryPathDTO result = droneManager.calcDeliveryPath(impossibleRequest);   // one call, not three
        assertTrue(validateDeliveryExecutionTime());
        assertEquals(0, result.getTotalCost());
        assertEquals(0, result.getTotalMoves());
        assertEquals(0, result.getDronePaths().length);
    }

    @Test
    void restrictedAreaTest() throws IOException {
        MedDispatchRecDTO[] requestDTO = loadMDRs("acrossRestrictedArea.json");
        MedDispatchRec[] request = Arrays.stream(requestDTO).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        DeliveryPathDTO result = droneManager.calcDeliveryPath(request);
        assertTrue(validateDeliveryExecutionTime());

        assertTrue(validateDelivery(result, requestDTO));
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
                    .map(mapper::mapMedDispatchRecDTOToMedDispatchRec)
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
