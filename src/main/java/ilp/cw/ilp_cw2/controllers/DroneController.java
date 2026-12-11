package ilp.cw.ilp_cw2.controllers;

import ilp.cw.ilp_cw2.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import org.apache.coyote.Response;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Stream;

@RestController
@RequestMapping("api/v1")
@SpringBootConfiguration
public class DroneController {
    Mapper mapper = new Mapper();
    private final DroneManager droneManager;

    // droneManager has different values depending on whether the endpoint, or local test values are being used
    public DroneController(DroneManager droneManager) throws IOException {
        this.droneManager = droneManager;
    }
    public DroneManager getDroneManager() {return droneManager;}

    @GetMapping("/dronesWithCooling/{state}")
    public ResponseEntity<List<String>> dronesWithCooling(@PathVariable Boolean state)
    {
        // This is a strange case because by default, "cooling = false" means that cooling isn't a requirement
        // So, drones that have cooling can still take the job, they just won't put the package in the cooled compartment
        // This means that we can't rely on the query+predicate system, so we need to filter directly using another method

        return ResponseEntity.ok(droneManager.getDronesWithCooling(state));
    }
    @GetMapping("/droneDetails/{id}")
    public ResponseEntity<Drone> droneDetails(@PathVariable String id)
    {
        Query query = new Query("id", "=", id);
        List<Drone> matching = droneManager.makeDroneQuery(query);
        if (matching.isEmpty())
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        else
        {
            return ResponseEntity.ok(matching.getFirst());
        }
    }
    @GetMapping("/queryAsPath/{attributeName}/{attributeValue}")
    public ResponseEntity<List<String>> queryAsPath(@PathVariable String attributeName, @PathVariable String attributeValue)
    {
        // Creates a custom query based on the path variables
        // Passes query to same DroneManager

        Query query = new Query(attributeName, "=", attributeValue);
        return ResponseEntity.ok(droneManager.makeDroneIDQuery(query));
    }
    @PostMapping("/query")
    public ResponseEntity<List<String>> query(@Valid @RequestBody Query[] queries)
    {
        if (Arrays.stream(queries).anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Array must not contain null elements");
        }
        // Takes all the queries, converts them into stream, passes them to DroneManager using overloaded method
        // Retrieves IDs on output

        Stream<Query> queryStream = Arrays.stream(queries);
        return ResponseEntity.ok(droneManager.makeDroneIDQuery(queryStream));
    }
    @PostMapping("/queryAvailableDrones")
    public ResponseEntity<List<String>> queryAvailableDrones(@Valid @NotEmpty @Size(max=100) @RequestBody MedDispatchRecDTO[] medDispatchRecDTOs)
    {
        if (Arrays.stream(medDispatchRecDTOs).anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Array must not contain null elements");
        }
        // This has a slightly different format because of availability being factored in
        // Maps the DTOs to records, then passes the records as they are and converts them to queries/predicates within the function
        MedDispatchRec[] medDispatchRecs = Arrays.stream(medDispatchRecDTOs).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        return new ResponseEntity<List<String>>(droneManager.makeDroneAvailabilityQuery(medDispatchRecs).stream().map(Drone::getId).toList(), HttpStatus.OK);
    }
    @PostMapping("/calcDeliveryPath")
    public ResponseEntity<DeliveryPathDTO> calcDeliveryPath(@Valid @NotEmpty @RequestBody @Size(max=100) MedDispatchRecDTO[] medDispatchRecDTOs)
    {
        if (Arrays.stream(medDispatchRecDTOs).anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Array must not contain null elements");
        }
        // Basic setup, converts DTOs to records like before and passes them straight to the function
        MedDispatchRec[] medDispatchRecs = Arrays.stream(medDispatchRecDTOs).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        return ResponseEntity.ok(droneManager.calcDeliveryPath(medDispatchRecs));
    }

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public ResponseEntity<Map<String, Object>> calcDeliveryPathAsGeoJson(@Valid @RequestBody MedDispatchRecDTO[] medDispatchRecDTOs)
    {
        if (Arrays.stream(medDispatchRecDTOs).anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Array must not contain null elements");
        }
        // Slightly longer since some data wrangling is needed to get results into the right format
        // Output stream converts a list of positions into a list of coordinates which satisfies the LineString format
        double[][] coordinates = Arrays.stream(droneManager.calcSingleDroneDeliveryPathForGeoJson(Arrays.stream(medDispatchRecDTOs).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new)))
                                    .map(p -> new double[] {p.getLng().doubleValue(), p.getLat().doubleValue() })
                                    .toArray(double[][]::new);

        Map<String, Object> geoJson = new HashMap<>();
        geoJson.put("properties", new HashMap<>());
        geoJson.put("type", "Feature");

        Map<String, Object> geometry = new HashMap<>();
        geometry.put("type", "LineString");
        geometry.put("coordinates", coordinates);

        geoJson.put("geometry", geometry);

        return ResponseEntity.ok(geoJson);
    }
}
