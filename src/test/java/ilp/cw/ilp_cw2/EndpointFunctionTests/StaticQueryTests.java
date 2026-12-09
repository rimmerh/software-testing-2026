package ilp.cw.ilp_cw2.EndpointFunctionTests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.cw.ilp_cw2.Drone;
import ilp.cw.ilp_cw2.DroneManager;
import ilp.cw.ilp_cw2.Mapper;
import ilp.cw.ilp_cw2.controllers.DroneController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.List;

public class StaticQueryTests {
    ObjectMapper mapper = new ObjectMapper();
    DroneController droneController = new DroneController(true);
    public StaticQueryTests() throws IOException {

    }
    // Can't function properly without mocking, so it's being removed for now
//    @Test
//    void droneCoolingTest(){
//        List<String> dronesWithCooling = droneController.dronesWithCooling(true).getBody();
//        List<String> dronesWithoutCooling = droneController.dronesWithCooling(false).getBody();
//
//        for (Drone drone: droneController.dr
//    }
    @Test
    void droneDetailsTest()
    {
        Drone drone1 = droneController.droneDetails("1").getBody();
        Drone drone10 = droneController.droneDetails("10").getBody();

        assert(drone1.getId().equals("1"));
        assert(drone10.getId().equals("10"));
    }
    @Test
    void droneDetails404Test()
    {
        assert(droneController.droneDetails("-1").getStatusCode().equals(HttpStatus.NOT_FOUND));
    }
}
