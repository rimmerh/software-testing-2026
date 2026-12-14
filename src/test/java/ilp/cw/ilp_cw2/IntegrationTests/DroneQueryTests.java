package ilp.cw.ilp_cw2.IntegrationTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.cw.ilp_cw2.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DroneQueryTests {
    private enum Outcome { RESULT, ERROR }

    // Assumes valid input since it'll sit after DTO validation
    private static final String CAPACITY_OP = ">=";            // drone capacity >= value
    private static final String MAX_COST_ATTRIBUTE = "costPerMove";
    private static final String MAX_COST_OP = "<";             // drone costPerMove < value

    private static List<Drone> drones = new ArrayList<>();
    private static DroneManager droneManager;

    @BeforeAll
    static void loadDrones() throws IOException {
        List<DroneDTO> droneDTOs = new ArrayList<>();
        try (InputStream in = DroneQueryTests.class.getResourceAsStream("/drones.json")) {
            droneDTOs = new ObjectMapper().readValue(in, new TypeReference<List<DroneDTO>>() {});
        }
        for (DroneDTO dto: droneDTOs){
            drones.add(new Drone(dto));
        }
        droneManager = Mockito.mock(DroneManager.class, Mockito.CALLS_REAL_METHODS);
        ReflectionTestUtils.setField(droneManager, "drones", drones);
    }

    // ======================================================================
    // Query construction
    // ======================================================================

    /** Builds the Query for one CSV field. */
    private static Query buildQuery(String field, String value) {
        return switch (field) {
            case "id", "heating", "cooling" -> new Query(field, "=", value);
            case "capacity" -> new Query("capacity", CAPACITY_OP, value);
            case "maxCost" -> new Query(MAX_COST_ATTRIBUTE, MAX_COST_OP, value);
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
    }

    private static List<Query> queriesFromAttributes(String id, String heating, String cooling,
                                                     String capacity, String maxCost) {
        return List.of(
                buildQuery("id", id),
                buildQuery("heating", heating),
                buildQuery("cooling", cooling),
                buildQuery("capacity", capacity),
                buildQuery("maxCost", maxCost)
        );
    }

    private static boolean matches(Drone d, Query query) {
        String value = query.getValue();
        return switch (query.getAttribute()) {
            case "id" -> Integer.parseInt(d.getId()) == Integer.parseInt(value);
            case "heating" -> String.valueOf(d.getHeating()).equals(value);
            case "cooling" -> String.valueOf(d.getCooling()).equals(value);
            case "capacity" -> d.getCapacity() >= Double.parseDouble(value);
            case "costPerMove" -> d.getCostPerMove() < Double.parseDouble(value);
            default -> throw new IllegalArgumentException("Unknown attribute: " + query.getAttribute());
        };
    }
    private static List<String> expectedIds(List<Query> queries) {
        return drones.stream()
                .filter(d -> queries.stream().allMatch(q -> matches(d, q)))
                .map(Drone::getId)
                .toList();
    }
    private static List<String> expectedIds(Query query) {
        return expectedIds(List.of(query));
    }
    /**
     * Exercises both Stream<Query> overloads. Because Predicate::and short-circuits, an unparseable
     * value only throws if some drone passes every earlier query, so whether a row errors depends
     * on the drone data. The reference implementation is used to decide, rather than a fixed column.
     */
    private static void checkCombinedQuery(String label, List<Query> queries) {
        // A Stream can only be consumed once, so build a fresh one per call.
        Supplier<Stream<Query>> streams = queries::stream;
        List<String> expected = expectedIds(queries);
        assertEquals(expected, droneManager.makeDroneIDQuery(streams.get()), label + " (IDs)");
        assertEquals(expected, droneManager.makeDroneQuery(streams.get()).stream().map(Drone::getId).toList(), label + " (drones)");
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/droneQueryPairwise.csv", numLinesToSkip = 1)
    void pairwiseValues(String label, String id, String heating, String cooling,
                             String capacity, String maxCost) {
        checkCombinedQuery(label, queriesFromAttributes(id, heating, cooling, capacity, maxCost));
    }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/droneQuerySingle.csv", numLinesToSkip = 1)
    void singleQuery(String label, String field, String value) {
        Query query = buildQuery(field, value);
        List<String> expected = expectedIds(query);
        assertEquals(expected, droneManager.makeDroneIDQuery(query), label + " (IDs)");
        assertEquals(expected,
                droneManager.makeDroneQuery(query).stream().map(Drone::getId).toList(),
                label + " (drones)");
    }

    @Test
    void pipelineCheck(){
        assert(false);
    }
}