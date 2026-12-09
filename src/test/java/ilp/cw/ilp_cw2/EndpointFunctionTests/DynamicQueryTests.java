package ilp.cw.ilp_cw2.EndpointFunctionTests;

import com.fasterxml.jackson.databind.ObjectMapper;
import ilp.cw.ilp_cw2.Query;
import ilp.cw.ilp_cw2.controllers.DroneController;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class DynamicQueryTests {
    ;
    ObjectMapper mapper = new ObjectMapper();
    DroneController droneController = new DroneController(true);

    public DynamicQueryTests() throws IOException {
    }

    @Test
    void queryAsPathIDTest()
    {
        List<String> id1 = droneController.queryAsPath("id", "1").getBody();
        List<String> id4 = droneController.queryAsPath("id", "4").getBody();
        List<String> id6 = droneController.queryAsPath("id", "6").getBody();
        List<String> id10 = droneController.queryAsPath("id", "10").getBody();

        List<String> id100 = droneController.queryAsPath("id", "100").getBody();

        assert(id1.size() == 1 && id1.getFirst().equals("1"));
        assert(id4.size() == 1 && id4.getFirst().equals("4"));
        assert(id6.size() == 1 && id6.getFirst().equals("6"));
        assert(id10.size() == 1 && id10.getFirst().equals("10"));

        assert(id100.isEmpty());
    }
    @Test
    void queryAsPathCapacityTest()
    {
        List<String> cap4 = droneController.queryAsPath("capacity", "4").getBody();
        List<String> expectedCap4 = Arrays.asList("1", "6");

        List<String> cap8 = droneController.queryAsPath("capacity", "8").getBody();
        List<String> expectedCap8 = Arrays.asList("2", "4", "7", "9");

        List<String> cap12 = droneController.queryAsPath("capacity", "12").getBody();
        List<String> expectedCap12 = Arrays.asList("5", "10");

        assert(cap4.equals(expectedCap4));
        assert(cap8.equals(expectedCap8));
        assert(cap12.equals(expectedCap12));
    }
    @Test
    void queryAsPathCoolingTest()
    {
        List<String> hasCooling = droneController.queryAsPath("cooling", "true").getBody();
        List<String> hasNoCooling = droneController.queryAsPath("cooling", "false").getBody();

        assert(hasCooling.equals(Arrays.asList("1", "5", "8", "9")));
        assert(hasNoCooling.equals(Arrays.asList("2", "3", "4", "6", "7", "10")));
    }
    @Test
    void queryAsPathHeatingTest()
    {
        List<String> hasHeating = droneController.queryAsPath("heating", "true").getBody();
        List<String> hasNoHeating = droneController.queryAsPath("heating", "false").getBody();

        assert(hasHeating.equals(Arrays.asList("1", "2", "4", "5", "6", "7", "9")));
        assert(hasNoHeating.equals(Arrays.asList("3", "8", "10")));
    }

    @Test
    void queryAsPathMaxMovesTest()
    {
        List<String> equals1000 = droneController.queryAsPath("maxMoves", "1000").getBody();
        List<String> equals1500 = droneController.queryAsPath("maxMoves", "1500").getBody();

        assert(equals1000.equals(Arrays.asList("2", "4", "7", "9")));
        assert(equals1500.equals(Arrays.asList("5", "10")));
    }
    @Test
    void queryAsPathCostPerMoveTest()
    {
        List<String> pointZeroFour = droneController.queryAsPath("costPerMove", "0.04").getBody();
        List<String> pointZeroOneFive = droneController.queryAsPath("costPerMove", "0.015").getBody();

        assert(pointZeroFour.equals(Arrays.asList("5", "8")));
        assert(pointZeroOneFive.equals(List.of("7")));
    }
    @Test
    void queryAsPathCostInitialTest()
    {
        List<String> onePointFour = droneController.queryAsPath("costInitial", "1.4").getBody();
        List<String> three = droneController.queryAsPath("costInitial", "3").getBody();

        assert(onePointFour.equals(Arrays.asList("4", "7", "10")));
        assert(three.equals(List.of("6")));
    }
    @Test
    void queryAsPathFinalInitialTest()
    {
        List<String> fivePointFour = droneController.queryAsPath("costFinal", "5.4").getBody();
        List<String> twoPointFive = droneController.queryAsPath("costFinal", "2.5").getBody();

        assert(fivePointFour.equals(List.of("2")));
        assert(twoPointFive.equals(List.of("4")));
    }
    @Test
    void queryTestSingle()
    {
        Query[] queries = new Query[] { new Query("capacity", "<", "10") };
        List<String> results = droneController.query(queries).getBody();

        assert(results.equals(Arrays.asList("1", "2", "4", "6", "7", "9")));
    }

    @Test
    void queryTestDouble()
    {
        Query[] queries = new Query[] { new Query("capacity", "<", "10"), new Query("cooling", "=", "true") };
        List<String> results = droneController.query(queries).getBody();

        assert(results.equals(Arrays.asList("1", "9")));
    }

    @Test
    void queryTestMultiple()
    {
        Query[] queries = new Query[] { new Query("capacity", "<", "10"),
                new Query("cooling", "=", "true"),
                new Query("maxMoves", ">", "1500")};
        List<String> results = droneController.query(queries).getBody();

        assert(results.equals(List.of("1")));
    }
    @Test
    void noDronesQueryTest()
    {
        Query[] queries = new Query[] { new Query("capacity", "=", "1000000") };
        List<String> results = droneController.query(queries).getBody();

        assert(results.isEmpty());
    }
}
