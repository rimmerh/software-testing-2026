package ilp.cw.ilp_cw2.EndpointFunctionTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ilp.cw.ilp_cw2.DroneDTO;
import ilp.cw.ilp_cw2.Mapper;
import ilp.cw.ilp_cw2.MedDispatchRec;
import ilp.cw.ilp_cw2.MedDispatchRecDTO;
import ilp.cw.ilp_cw2.controllers.DroneController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class DroneAvailabilityQueryTests {
    private ObjectMapper objectMapper;
    private final Mapper mapper;
    private final MedDispatchRecDTO[] medDispatchRecs;

    DroneController droneController = new DroneController(true);
    public DroneAvailabilityQueryTests() throws IOException {

        objectMapper = new ObjectMapper();
        mapper = new Mapper();
        objectMapper.registerModule(new JavaTimeModule());

        medDispatchRecs = objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/medDispatchRec.json")
                .toFile(), new TypeReference<List<MedDispatchRecDTO>>() {}).toArray(MedDispatchRecDTO[]::new);
    }

    @Test
    void droneAvailabilityQuerySingleTest()
    {
        objectMapper.registerModule(new JavaTimeModule());
        List<String> result = droneController.queryAvailableDrones(Arrays.stream(medDispatchRecs)
                .limit(1).toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(result.equals(Arrays.asList("1", "3", "6", "8", "9")));
    }
    @Test
    void droneAvailabilityQueryDoubleTest()
    {
        objectMapper.registerModule(new JavaTimeModule());
        String check = "Check";
        List<String> result = droneController.queryAvailableDrones(Arrays.stream(medDispatchRecs)
                .limit(2).toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(result.equals(Arrays.asList("1", "8", "9")));
    }
    @Test
    void droneAvailabilityQueryMultipleTest()
    {
        objectMapper.registerModule(new JavaTimeModule());
        String check = "Check";
        List<String> result = droneController.queryAvailableDrones(Arrays.stream(medDispatchRecs)
                .limit(3).toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(result.equals(List.of("1")));
    }
    @Test
    void noDronesAvailableTest()
    {
        objectMapper.registerModule(new JavaTimeModule());
        String check = "Check";
        List<String> result = droneController.queryAvailableDrones(Arrays.stream(medDispatchRecs)
                .toArray(MedDispatchRecDTO[]::new)).getBody();

        assert(result.isEmpty());
    }
}
