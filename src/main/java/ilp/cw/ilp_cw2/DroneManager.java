package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toList;

public class DroneManager {

    private List<Drone> drones;
    private List<ServicePoint> servicePoints;
    private ServicePointDrones[] servicePointDrones;
    private List<Region> restrictedAreas;
    public DroneManager(Mapper externalMapper, Boolean testing) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        if (testing)
        {
            // Pulls data from local test files
            drones = mapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/drones.json").toFile(), new TypeReference<List<DroneDTO>>() {})
                    .stream().map(externalMapper::mapDroneDTOToDrone).toList();
            servicePoints = mapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/servicePoints.json").toFile(), new TypeReference<List<ServicePointDTO>>() {})
                    .stream().map(externalMapper::servicePointDTOToServicePoint).toList();
            servicePointDrones = mapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/servicePointDrones.json").toFile(), new TypeReference<List<ServicePointDrones>>() {})
                    .toArray(ServicePointDrones[]::new);
            restrictedAreas = mapper.readValue(Paths.get("src/main/java/ilp/cw/ilp_cw2/testJson/restrictedAreas.json").toFile(), new TypeReference<List<RestrictedAreaDTO>>() {})
                    .stream().map(externalMapper::restrictedAreaDTOToRegion).toList();
        }
        else
        {
            // Pulls data from pre-configured endpoint
            EndpointConfig endpointConfig = new EndpointConfig();

            Path check = Paths.get("").resolve("testJson").resolve("drones.json");

            drones = endpointConfig.retrieveFromEndpoint(DroneDTO.class, "/drones")
                    .stream()
                    .map(externalMapper::mapDroneDTOToDrone)
                    .toList();

            servicePoints = endpointConfig.retrieveFromEndpoint(ServicePointDTO.class, "/service-points")
                    .stream()
                    .map(externalMapper::servicePointDTOToServicePoint)
                    .toList();

            servicePointDrones = endpointConfig.retrieveFromEndpoint(ServicePointDrones.class, "/drones-for-service-points")
                    .toArray(ServicePointDrones[]::new);

            restrictedAreas = endpointConfig.retrieveFromEndpoint(RestrictedAreaDTO.class, "restricted-areas")
                    .stream()
                    .map(externalMapper::restrictedAreaDTOToRegion)
                    .toList();
        }
    }
    public DroneManager()
    {
        // Override meant for Mocking
        // Drones / ServicePoints / ServicePointDrones / RestrictedAreas are injected as needed
    }

    public DeliveryPathDTO calcDeliveryPath(MedDispatchRec[] medDispatchRecs) {
        // Filter any drones which can't make all deliveries
        // Note: Does not require that drones complete all deliveries in one trip,
        // there may be cases where they have to return to the service point midway through
        List<Drone> availableDrones = makeDroneAvailabilityQuery(medDispatchRecs);
        if (availableDrones.isEmpty()) {
            // Return empty dronePath if no drones are available
            return new DeliveryPathDTO(0, 0, new DronePath[0]);
        } else {

            // Allocate a drone to each assignment based on distance, cost, and capacity
            List<DroneAssignment> droneAssignments = allocateDrones(availableDrones, medDispatchRecs);
            int totalMoves = 0;
            double totalCost = 0;

            // Executes deliveries, incrementing totalCost and totalMoves
            List<DronePath> dronePaths = new ArrayList<>();
            for (DroneAssignment da : droneAssignments.stream().filter(d -> !d.getAssignments().isEmpty()).toList()) {
                DronePath dronePath = new DronePath(da.getDrone().getId(), makeDelivery(da.getDrone(), da.getAssignments().toArray(MedDispatchRec[]::new)));
                dronePaths.add(dronePath);

                int moves = stream(dronePath.getDeliveries()).map(dfp -> dfp.getFlightPath().length).reduce(0, Integer::sum);
                totalMoves += moves;
                totalCost += moves * da.getDrone().getCostPerMove() + da.getDrone().getCostInitial() + da.getDrone().getCostFinal();
            }

            return new DeliveryPathDTO(totalCost, totalMoves, dronePaths.toArray(DronePath[]::new));
        }
    }
    private List<DroneAssignment> allocateDrones(List<Drone> availableDrones, MedDispatchRec[] medDispatchRecs)
    {
        // For each dispatch, take each drone and calculate it's expected cost-to-dispatch
        // Take the "closest" drone with space remaining in its capacity, and which can make the dispatch safely, and assign it to that dispatch

        // If there aren't drones available, then we need to recall some of them, but we want to leave this until the end if we can
        // So, if we have a stack of MDRs, and we can't fill one, then we just sort it to the back of the list

        List<DroneAssignment> droneAssignments = availableDrones.stream().map(d -> new DroneAssignment(d, getServicePointForDrone(d))).toList();

        // This can sort MDRs by the number of drones in the air that can fulfill it
        Comparator<MedDispatchRec> mdrComparator = Comparator.comparing(
                mdr -> droneAssignments.stream().filter(da -> da.canHandleAssignment(mdr)).toList().size());

        for (MedDispatchRec medDispatchRec : medDispatchRecs) {
            // Puts most "available" MDRs at the front
            // Means that we only need to do a recall if none of the drones can fulfill any of the MDRs
            // It also means that full recalls are justified, since if the drones can't fill out anything else, they might as well come back
            Arrays.sort(medDispatchRecs, mdrComparator.reversed());

            // Used to rank the drones by "closeness" (factoring in cost) to the delivery point
            Comparator<DroneAssignment> droneAssignmentComparator = Comparator.comparing(
                    d -> d.getCostTo(medDispatchRec));

            // Sorts available drones by closeness
            List<DroneAssignment> availableDAs = droneAssignments.stream().filter(da -> da.canHandleAssignment(medDispatchRec))
                    .sorted(droneAssignmentComparator)
                    .toList();

            // If no drones are available, assume they're all either full or about to run out of moves
            // In this case, we recall all drones, and continue from that point
            if (availableDAs.isEmpty()) {
                for (DroneAssignment da : droneAssignments) {
                    da.recallDrone();
                }
            } else {
                // Otherwise, add the best-suited drone to the assignment
                availableDAs.getFirst().addAssignment(medDispatchRec);
            }
        }

        return droneAssignments;
    }

    public Position[] calcSingleDroneDeliveryPathForGeoJson(MedDispatchRec[] medDispatchRecs)
    {
        // Less complicated, since the spec guarantees that one drone can complete all deliveries in one flight
        List<Drone> availableDrones = new ArrayList<>(makeDroneAvailabilityQuery(medDispatchRecs));

        // Returns an empty coordinate structure if no drones are available (just in case)
        if (availableDrones.isEmpty()) { return new Position[0]; }
        else {
            // Sorts drones roughly by their average closeness across all delivery points
            Comparator<Drone> droneScoreComparator = Comparator.comparing(
                    d -> d.getAverageScore(getServicePointForDrone(d), medDispatchRecs));

            availableDrones.sort(droneScoreComparator);

            // Makes dispatch using whichever drone should (in theory) have the lowest cost
            // Just works off heuristic distance, doesn't account for the drone's actual path
            return stream(makeDelivery(availableDrones.getFirst(), medDispatchRecs)).map(DeliveryFlightPath::getFlightPath)
                    .flatMap(Arrays::stream)
                    .toArray(Position[]::new);
        }
    }
    private List<Position> prepareFlightPath(Drone drone, MedDispatchRec[] medDispatchRecs)
    {
        // Converts a drone's service point and a list of deliveries into a list of positions
        // The drone pathfinds from each position to the next in sequence
        List<Position> deliveryPoints = new ArrayList<>(stream(medDispatchRecs).map(MedDispatchRec::getDeliveryPosition).toList());
        List<Position> flightPath = new ArrayList<>();

        // Adds the drone's service point as a starting point
        flightPath.addFirst(getServicePointForDrone(drone));
        int totalSteps = 0;
        for (Position next: deliveryPoints)
        {
            // Brings in the previous stop so that it can check the distance between it and the next stop
            Position current = flightPath.getLast();
            int remainingSteps = drone.getMaxMoves() - totalSteps - (current.distanceTo(next).add(next.distanceTo(getServicePointForDrone(drone))).divide(BigDecimal.valueOf(0.00015), RoundingMode.DOWN)).intValue();
            if (remainingSteps < 0)
            {
                // If the trip cannot be made without exceeding the drone's maxMoves, a stop at the service point is scheduled
                flightPath.add(getServicePointForDrone(drone));
                flightPath.add(next);
                totalSteps = 0;
            }
            else {
                // Otherwise, the drone is free to move to its next delivery point
                flightPath.add(next);
                totalSteps += current.distanceTo(next).divide(BigDecimal.valueOf(0.00015), RoundingMode.DOWN).intValue();
            }
        }
        flightPath.add(getServicePointForDrone(drone));
        return flightPath;
    }
    private DeliveryFlightPath[] makeDelivery(Drone drone, MedDispatchRec[] medDispatchRecs)
    {
        List<Position> flightPath = prepareFlightPath(drone, medDispatchRecs);
        List<DeliveryFlightPath> flightPaths = new ArrayList<>();

        // Custom logic with the medical dispatch records is needed so that returning flights have the same dispatch ID
        // as the flights to that original delivery position
        int mdrCount = 0;
        for (int fpCount = 0; fpCount < flightPath.size() - 1; fpCount++) {
            if (fpCount == flightPath.size() - 2)
            {
                // Final flight
                // Routes back to the service point without immediately scheduling another flight
                DeliveryFlightPath newPath = calculatePathToDeliveryPoint(flightPath.get(fpCount), flightPath.get(fpCount + 1), drone, medDispatchRecs[mdrCount - 1]);
                flightPaths.add(newPath);
            }
            else if (flightPath.get(fpCount + 1).matches(getServicePointForDrone(drone)))
            {
                // Return to base followed by next delivery
                // Increments the flightpath again since two stops are made
                // This setup is needed to keep the medical dispatch IDs consistent
                DeliveryFlightPath legOne = calculatePathToDeliveryPoint(flightPath.get(fpCount), flightPath.get(fpCount + 1), drone, medDispatchRecs[mdrCount - 1]);
                DeliveryFlightPath legTwo = calculatePathToDeliveryPoint(flightPath.get(fpCount + 1), flightPath.get(fpCount + 2), drone, medDispatchRecs[mdrCount]);
                flightPaths.add(new DeliveryFlightPath(legOne.getDeliveryID(), Stream.concat(stream(legOne.getFlightPath()), stream(legTwo.getFlightPath())).toArray(Position[]::new)));
                fpCount++;
            }
            else
            {
                // Standard delivery
                DeliveryFlightPath newPath = calculatePathToDeliveryPoint(flightPath.get(fpCount), flightPath.get(fpCount + 1), drone, medDispatchRecs[mdrCount]);
                // .hover() repeats the last location in the flightpath
                newPath.hover();
                flightPaths.add(newPath);
                mdrCount++;
            }
        }
        return flightPaths.toArray(DeliveryFlightPath[]::new);
    }
    private DeliveryFlightPath calculatePathToDeliveryPoint(Position start, Position end, Drone drone, MedDispatchRec medDispatchRec)
    {
        List<Position> flightPath = new ArrayList<>();
        Position current = start;
        flightPath.add(start);

        // Continuously calls for the next step in the A* sequence while it's current position is not "close" to the destination
        while (current.distanceTo(end).compareTo(BigDecimal.valueOf(0.00015)) > 0)
        {
            current = aStarGetNextStep(start, current, end, drone, flightPath);
            flightPath.add(current);
        }

        // Adds the exact destination to the flight path, as the drone can ordinarily move in fixed steps, and needs to be
        // lined up exactly for the flightpath to be considered valid
        flightPath.add(end);
        return new DeliveryFlightPath(medDispatchRec.getId(), flightPath.toArray(Position[]::new));
    }

    private Position aStarGetNextStep(Position origin, Position current, Position destination, Drone drone, List<Position> flightPath)
    {
        List<Double> compassAngles = Arrays.asList(0.0, 22.5, 45.0, 67.5, 90.0, 112.5, 135.0, 157.5, 180.0, 202.5, 225.0, 247.5, 270.0, 292.5, 315.0, 337.5);

        // Takes the compass angles above, and maps each one to the position that the drone would be in if it took a step in that direction
        // Then, filters these positions to exclude ones which would be "close" to any on the existing flightpath
        // This makes sure that the drone can't get stuck in loops
        List<Position> positions = compassAngles.stream()
                .map(ca -> current.nextPosition(ca, BigDecimal.valueOf(0.00015)))
                .filter(p -> flightPath.stream().noneMatch(fp -> fp.distanceTo(p).compareTo(BigDecimal.valueOf(0.00015)) < 0))
                .toList();

        // Once the positions are ready, they're mapped onto HeuristicEvaluation objects
        // These store the heuristic score (Euclidean distance to destination)
        // and a field for checking whether the position falls within a restricted zone
        // Finally, the objects are ranked by closeness to the destination, and the position associated with the winner is chosen
        List<HeuristicEvaluation> evals = positions.stream()
                .map(p -> aStarEvaluateNextStep(p, origin, destination, drone))
                .filter(HeuristicEvaluation::getAllowed)
                .sorted(Comparator.comparing(HeuristicEvaluation::getScore))
                .toList();

        return evals.getFirst().getPosition();
    }
    private HeuristicEvaluation aStarEvaluateNextStep(Position position, Position origin, Position destination, Drone drone)
    {
        // Calculates heuristic distance, and determines whether the move is "legal"
        double distanceToDestination = position.distanceTo(destination).doubleValue();
        boolean isMoveAllowed = restrictedAreas.stream().noneMatch(r -> r.containsPosition(position));

        return new HeuristicEvaluation(distanceToDestination, isMoveAllowed, position);
    }
    public List<Drone> makeDroneAvailabilityQuery(MedDispatchRec[] medDispatchRecs)
    {
        // Availability Check
        List<String> availableDroneIDs = stream(servicePointDrones)
                .map(spd -> spd.getAvailableDroneIDs(medDispatchRecs))
                .flatMap(List::stream)
                .toList();

        List<Drone> availableDrones = drones.stream().filter(d -> availableDroneIDs.contains(d.getId())).toList();

        // Attribute Check
        availableDrones = availableDrones.stream()
                .filter(stream(medDispatchRecs).map(mdr -> mdr.getQueries().stream()
                                .map(Query::getPredicate).reduce(x -> true, Predicate::and))
                        .reduce(x -> true, Predicate::and))
                .toList();

        // maxCost Check
        return availableDrones.stream()
                .filter(d -> stream(medDispatchRecs).filter(mdr -> mdr.getMaxCost() > 0).allMatch(mdr -> evaluateCostForJourney(d, getServicePointForDrone(d), mdr.getDeliveryPosition()) < mdr.getMaxCost()))
                .toList();
    }
    // Version used for most endpoints (except droneDetails), returns IDs
    // Overloaded methods for single / multiple queries
    public List<String> makeDroneIDQuery(Query query)
    {
        return drones.stream()
                .filter(query.getPredicate())
                .map(Drone::getId)
                .toList();
    }
    public List<String> makeDroneIDQuery(Stream<Query> queries)
    {
        return drones.stream()
                .filter(queries
                        .map(Query::getPredicate)
                        .reduce(x -> true, Predicate::and))
                .map(Drone::getId)
                .toList();
    }
    // Version used internally, returns drone objects
    // Same overloads
    public List<Drone> makeDroneQuery(Query query)
    {
        return drones.stream()
                .filter(query.getPredicate())
                .toList();
    }
    public List<Drone> makeDroneQuery(Stream<Query> queries)
    {
        return drones.stream()
                .filter(queries
                        .map(Query::getPredicate)
                        .reduce(x -> true, Predicate::and))
                .toList();
    }
    public List<String> getDronesWithCooling(Boolean state)
    {
        return drones
                .stream()
                .filter(d -> d.getCooling() == state)
                .map(Drone::getId)
            .toList();
    }

    private double evaluateCostForJourney(Drone drone, Position start, Position end)
    {
        // Multiply by two because it's there and back
        return (start.distanceTo(end).divide(BigDecimal.valueOf(0.00015), RoundingMode.HALF_UP)).doubleValue() * drone.getCostPerMove() * 2 + drone.getCostInitial() + drone.getCostFinal();
    }
    public Position getServicePointForDrone(Drone drone)
    {
        String spdID = stream(servicePointDrones).filter(spd -> spd.hasDrone(drone.getId()))
                .findFirst()
                .get()
                .getServicePointId();

        return servicePoints.stream().filter(sp -> sp.getId().equals(spdID))
                .findFirst()
                .get()
                .getPosition();
    }

    public List<Drone> getDrones() {
        return drones;
    }

    public void setDrones(List<Drone> drones) {
        this.drones = drones;
    }

    public List<ServicePoint> getServicePoints() {
        return servicePoints;
    }

    public void setServicePoints(List<ServicePoint> servicePoints) {
        this.servicePoints = servicePoints;
    }

    public ServicePointDrones[] getServicePointDrones() {
        return servicePointDrones;
    }

    public void setServicePointDrones(ServicePointDrones[] servicePointDrones) {
        this.servicePointDrones = servicePointDrones;
    }

    public List<Region> getRestrictedAreas() {
        return restrictedAreas;
    }

    public void setRestrictedAreas(List<Region> restrictedAreas) {
        this.restrictedAreas = restrictedAreas;
    }
}
