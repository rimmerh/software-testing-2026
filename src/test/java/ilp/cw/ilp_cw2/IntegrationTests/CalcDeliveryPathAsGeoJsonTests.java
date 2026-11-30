package ilp.cw.ilp_cw2.IntegrationTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.*;
import ilp.cw.ilp_cw2.controllers.DroneController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class CalcDeliveryPathAsGeoJsonTests {
    private ObjectMapper objectMapper;
    private final Mapper mapper;
    private final MedDispatchRecDTO[] medDispatchRecs;
    private final MedDispatchRecDTO[] multiDroneMedDispatchRecs;

    DroneController droneController = new DroneController(true);

    public CalcDeliveryPathAsGeoJsonTests() throws IOException {

        objectMapper = new ObjectMapper();
        mapper = new Mapper();
        objectMapper.registerModule(new JavaTimeModule());

        medDispatchRecs = objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/medDispatchRec.json")
                .toFile(), new TypeReference<List<MedDispatchRecDTO>>() {
        }).toArray(MedDispatchRecDTO[]::new);

        multiDroneMedDispatchRecs = objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/multiDroneDeliveryMDR.json")
                .toFile(), new TypeReference<List<MedDispatchRecDTO>>() {
        }).toArray(MedDispatchRecDTO[]::new);
    }
    @Test
    void deliveryTest()
    {
        Map<String, Object> geoJson = droneController.calcDeliveryPathAsGeoJson(Arrays.stream(medDispatchRecs)
                .limit(1).toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(geoJson.get("type").equals("Feature"));
        assert(geoJson.get("properties").equals(new HashMap<>()));

        assert(geoJson.containsKey("geometry"));
        Map<String, Object> geometry = (Map<String, Object>) geoJson.get("geometry");
        assert(geometry.get("type").equals("LineString"));
        assert(geometry.get("coordinates").getClass().equals(double[][].class));
    }
    @Test
    void emptyDeliveryTest()
    {
        Map<String, Object> geoJson = droneController.calcDeliveryPathAsGeoJson(Arrays.stream(medDispatchRecs)
                .toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(geoJson.get("type").equals("Feature"));
        assert(geoJson.get("properties").equals(new HashMap<>()));

        assert(geoJson.containsKey("geometry"));
        Map<String, Object> geometry = (Map<String, Object>) geoJson.get("geometry");
        assert(geometry.get("type").equals("LineString"));
        assert(geometry.get("coordinates").getClass().equals(double[][].class));
        double[][] coordinates = (double[][]) geometry.get("coordinates");
        assert(coordinates.length == 0);
    }
}