package ilp.cw.ilp_cw2.IntegrationTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.cw.ilp_cw2.Drone;
import ilp.cw.ilp_cw2.Query;
import ilp.cw.ilp_cw2.DroneManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DroneQueryTests {
    private enum Outcome { RESULT, ERROR }
    private static final String CAPACITY_OP = ">=";            // drone capacity >= value
    private static final String MAX_COST_ATTRIBUTE = "costPerMove";
    private static final String MAX_COST_OP = "<=";            // drone costPerMove <= value

    private static List<Drone> drones;
    private static DroneManager droneManager;

    @BeforeAll
    static void loadDrones() throws IOException {
        try (InputStream in = DroneQueryTests.class.getResourceAsStream("/drones.json")) {
            drones = new ObjectMapper().readValue(in, new TypeReference<List<Drone>>() {});
        }
        droneManager = new DroneManager(drones);
    }

    /** Builds the Query for one CSV field. Adjust if your Query constructor differs. */
    private static Query buildQuery(String field, String value) {
        return switch (field) {
            case "id", "heating", "cooling" -> new Query(field, "=", value);
            case "capacity" -> new Query("capacity", CAPACITY_OP, value);
            case "maxCost" -> new Query(MAX_COST_ATTRIBUTE, MAX_COST_OP, value);
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
    }

    // Independent implementation
    private static boolean matches(Drone d, Query query) {
        String field = query.getAttribute();
        String value = query.getValue();
        return switch (field) {
            case "id" -> value.equals(d.getId());
            case "heating" -> Boolean.parseBoolean(value) == Boolean.TRUE.equals(d.getHeating());
            case "cooling" -> Boolean.parseBoolean(value) == Boolean.TRUE.equals(d.getCooling());
            case "capacity" -> d.getCapacity() >= Double.parseDouble(value);
            case "maxCost" -> d.getCostPerMove() <= Double.parseDouble(value);
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
    }

    // ======================================================================
    // Helpers
    // ======================================================================
    private static List<String> expectedIds(Query query) {
        return drones.stream()
                .filter(d -> matches(d, query))
                .map(Drone::getId)
                .toList();
    }

    private static List<Query> queriesFromAttributes(String id, String heating, String cooling, String capacity, String maxCost) {
        List<Query> queries = new ArrayList<Query>() {
            new void Query("heating", "=",heating)
        };
        return m;
    }

    /** Exercises both Stream<Query> overloads. */
    private static void checkCombinedQuery(String label, Map<String, String> criteria, Outcome outcome) {
        // A Stream can only be consumed once, so build a fresh one per call.
        Supplier<Stream<Query>> queries = () -> criteria.entrySet().stream()
                .map(e -> buildQuery(e.getKey(), e.getValue()));

        if (outcome == Outcome.ERROR) {
            assertThrows(RuntimeException.class, () -> droneManager.makeDroneQuery(queries.get()), label);
            assertThrows(RuntimeException.class, () -> droneManager.makeDroneIDQuery(queries.get()), label);
            return;
        }

        List<String> expected = expectedIds(criteria);
        assertEquals(expected, droneManager.makeDroneIDQuery(queries.get()), label + " (IDs)");
        assertEquals(expected,
                droneManager.makeDroneQuery(queries.get()).stream().map(Drone::getId).toList(),
                label + " (drones)");
    }

    // ======================================================================
    // Tests
    // ======================================================================

    /** Pairwise over every value in the spec, including illegal ones (20 rows). */
    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/droneQueryPairwise.csv", numLinesToSkip = 1)
    void pairwiseAllValues(String label, String id, String heating, String cooling,
                           String capacity, String maxCost, Outcome outcome) {
        checkCombinedQuery(label, queriesFromAttributes(id, heating, cooling, capacity, maxCost), outcome);
    }

    /** Pairwise over legal values only (12 rows), so every row reaches the filtering logic. */
    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/droneQueryPairwiseLegal.csv", numLinesToSkip = 1)
    void pairwiseLegalValues(String label, String id, String heating, String cooling,
                             String capacity, String maxCost, Outcome outcome) {
        checkCombinedQuery(label, queriesFromAttributes(id, heating, cooling, capacity, maxCost), outcome);
    }

    /** One value at a time: exercises the single-Query overloads and isolates each illegal value. */
    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/droneQuerySingle.csv", numLinesToSkip = 1)
    void singleQuery(String label, String field, String value, Outcome outcome) {
        if (outcome == Outcome.ERROR) {
            assertThrows(RuntimeException.class,
                    () -> droneManager.makeDroneQuery(buildQuery(field, value)), label);
            assertThrows(RuntimeException.class,
                    () -> droneManager.makeDroneIDQuery(buildQuery(field, value)), label);
            return;
        }

        Query query = buildQuery(field, value);
        List<String> expected = expectedIds(Map.of(field, value));
        assertEquals(expected, droneManager.makeDroneIDQuery(query), label + " (IDs)");
        assertEquals(expected,
                droneManager.makeDroneQuery(query).stream().map(Drone::getId).toList(),
                label + " (drones)");
    }
}
}
