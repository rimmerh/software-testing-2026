package ilp.cw.ilp_cw2.controllers;

import ilp.cw.ilp_cw2.*;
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
    public DroneController() throws IOException {
        droneManager = new DroneManager(mapper, false);
    }
    public DroneController(Boolean testing) throws IOException{
        droneManager = new DroneManager(mapper, testing);
    }
    public DroneManager getDroneManager() {return droneManager;}

    @GetMapping("/dronesWithCooling/{state}")
    public ResponseEntity<List<Drone>> dronesWithCooling(@PathVariable Boolean state)
    {
        List<Drone> correctDrones = droneManager.getDrones().stream().filter(d -> d.getCooling() == state).toList();
        return ResponseEntity.ok(correctDrones);
    }
    @GetMapping("/droneDetails/{id}")
    public ResponseEntity<Drone> droneDetails(@PathVariable String id)
    {
        List<Drone> matching = droneManager.getDrones().stream().filter(d -> Objects.equals(d.getId(), id)).toList();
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
        // Filters the drones available under droneManager based on the query
        Query query = new Query(attributeName, "=", attributeValue);
        return ResponseEntity.ok(droneManager.getDrones().stream().filter(query.getPredicate()).map(Drone::getId).toList());
    }
    @PostMapping("/query")
    public ResponseEntity<List<String>> query(@RequestBody Query[] queries)
    {
        // Takes all the queries, converts them into predicates, then uses .reduce() to chain all the predicates together using AND
        // Filters droneManager's drones by this combined predicate
        List<Predicate<Drone>> predicates = Arrays.stream(queries).map(Query::getPredicate).toList();
        return ResponseEntity.ok(droneManager.getDrones().stream().filter(predicates.stream()
                .reduce(x -> true, Predicate::and)).map(Drone::getId).toList());
    }
    @PostMapping("/queryAvailableDrones")
    public ResponseEntity<List<String>> queryAvailableDrones(@RequestBody MedDispatchRecDTO[] medDispatchRecDTOs)
    {
        // This has a slightly different format because of availability being factored in
        // Maps the DTOs to records, then passes the records as they are and converts them to queries/predicates within the function
        MedDispatchRec[] medDispatchRecs = Arrays.stream(medDispatchRecDTOs).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        return new ResponseEntity<List<String>>(droneManager.makeDroneAvailabilityQuery(medDispatchRecs).stream().map(Drone::getId).toList(), HttpStatus.OK);
    }
    @PostMapping("/calcDeliveryPath")
    public ResponseEntity<DeliveryPathDTO> calcDeliveryPath(@RequestBody MedDispatchRecDTO[] medDispatchRecDTOs)
    {
        // Basic setup, converts DTOs to records like before and passes them straight to the function
        MedDispatchRec[] medDispatchRecs = Arrays.stream(medDispatchRecDTOs).map(MedDispatchRec::new).toArray(MedDispatchRec[]::new);
        return ResponseEntity.ok(droneManager.calcDeliveryPath(medDispatchRecs));
    }

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public ResponseEntity<Map<String, Object>> calcDeliveryPathAsGeoJson(@RequestBody MedDispatchRecDTO[] medDispatchRecDTOs)
    {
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
