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
import java.util.List;
import java.util.stream.IntStream;

public class CalcDeliveryPathTests {
    private ObjectMapper objectMapper;
    private final Mapper mapper;
    private final MedDispatchRecDTO[] medDispatchRecs;
    private final MedDispatchRecDTO[] multiDroneMedDispatchRecs;

    DroneController droneController = new DroneController(true);

    public CalcDeliveryPathTests() throws IOException {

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
    void singleDeliveryTest()
    {
        assert(validateDelivery(droneController.calcDeliveryPath(Arrays.stream(medDispatchRecs)
                .limit(1).toArray(MedDispatchRecDTO[]::new)).getBody(), medDispatchRecs));
    }

    @Test
    void multiDeliveryTest()
    {
        assert(validateDelivery(droneController.calcDeliveryPath(Arrays.stream(medDispatchRecs)
                .limit(3).toArray(MedDispatchRecDTO[]::new)).getBody(), medDispatchRecs));
    }
    @Test
    void multipleDroneDeliveryTest()
    {
        assert(validateDelivery(droneController.calcDeliveryPath(Arrays.stream(multiDroneMedDispatchRecs)
                .toArray(MedDispatchRecDTO[]::new)).getBody(), multiDroneMedDispatchRecs));
    }
    @Test
    void noDronesAvailableTest()
    {
        MedDispatchRecDTO[] impossibleRequest = new MedDispatchRecDTO[1];
        impossibleRequest[0] = new MedDispatchRecDTO("1", LocalDate.parse("2025-01-01"), LocalTime.parse("12:00"), new Requirement(), new Position(0, 0));

        assert(droneController.calcDeliveryPath(impossibleRequest).getBody().getTotalCost() == 0);
        assert(droneController.calcDeliveryPath(impossibleRequest).getBody().getTotalMoves() == 0);
        assert(droneController.calcDeliveryPath(impossibleRequest).getBody().getDronePaths().length == 0);
    }
    @Test
    void restrictedAreaTest() throws IOException {
        MedDispatchRecDTO[] testRequest = objectMapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/acrossRestrictedArea.json")
                .toFile(), new TypeReference<List<MedDispatchRecDTO>>() {
        }).toArray(MedDispatchRecDTO[]::new);

        assert(validateDelivery(droneController.calcDeliveryPath(testRequest).getBody(), testRequest));
        assert(Arrays.stream(droneController.calcDeliveryPath(testRequest).getBody().getDronePaths())
                .allMatch(dp -> Arrays.stream(dp.getDeliveries())
                        .allMatch(dfp -> Arrays.stream(dfp.getFlightPath())
                                .allMatch(p -> droneController.getDroneManager().getRestrictedAreas().stream()
                                        .noneMatch(r -> r.containsPosition(p))))));
    }

    private boolean validateDelivery(DeliveryPathDTO dto, MedDispatchRecDTO[] mdrs)
    {
        DronePath[] dronePaths = dto.getDronePaths();
        DeliveryFlightPath[] flightPaths = Arrays.stream(dronePaths).map(DronePath::getDeliveries).flatMap(Arrays::stream)
                .toArray(DeliveryFlightPath[]::new);

        for (DronePath dp: dronePaths)
        {
            Drone drone = droneController.getDroneManager().getDrones().stream()
                    .filter(d -> d.getId().equals(dp.getDroneId()))
                    .toList()
                    .getFirst();

            Position servicePoint = droneController.getDroneManager().getServicePointForDrone(drone);

            List<Position> deliveryPositions = Arrays.stream(mdrs)
                    .map(mapper::mapMedDispatchRecDTOToMedDispatchRec)
                    .map(MedDispatchRec::getDeliveryPosition).toList();

            for (DeliveryFlightPath dfp: dp.getDeliveries())
            {
                List<Position> flightPathAsList = Arrays.stream(dfp.getFlightPath()).toList();

                boolean startCheck = startCheck(flightPathAsList, deliveryPositions, servicePoint);
                boolean endCheck = endCheck(flightPathAsList, deliveryPositions, servicePoint);
                boolean hoverCheck = hoverCheck(flightPathAsList, deliveryPositions, servicePoint);

                if (!(startCheck && endCheck && hoverCheck))
                {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean startCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint)
    {
        // Does every flightPath start at either the service point or a previous delivery location?
        return flightPathAsList.getFirst().matches(servicePoint)
                || deliveryPositions.stream().anyMatch(p -> p.matches(flightPathAsList.getFirst()));
    }
    private boolean endCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint)
    {
        // Does every flightPath end at either a delivery location or a servicePoint?
        return flightPathAsList.getLast().matches(servicePoint)
                || deliveryPositions.stream().anyMatch(p -> p.matches(flightPathAsList.getLast()));
    }

    private boolean hoverCheck(List<Position> flightPathAsList, List<Position> deliveryPositions, Position servicePoint)
    {
        // Does every flight path hover at a delivery location, unless it's the final flight?
        Position[] repeats = IntStream.range(1, flightPathAsList.size())
                .filter(i -> flightPathAsList.get(i).equals(flightPathAsList.get(i-1)))
                .mapToObj(flightPathAsList::get)
                .toArray(Position[]::new);

        return flightPathAsList.getLast().matches(servicePoint)
                || (repeats.length == 1 && deliveryPositions.stream().anyMatch(p -> p.matches(repeats[0])));
    }
}
