package ilp.cw.ilp_cw2.IntegrationTests;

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
    @Test
    void droneCoolingTest(){
        List<Drone> dronesWithCooling = droneController.dronesWithCooling(true).getBody();
        List<Drone> dronesWithoutCooling = droneController.dronesWithCooling(false).getBody();

        assert(dronesWithCooling.stream().allMatch(Drone::getCooling));
        assert(dronesWithoutCooling.stream().noneMatch(Drone::getCooling));
    }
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
