package ilp.cw.ilp_cw2;

import java.math.BigDecimal;

public class Mapper {

    private final BigDecimal distance = BigDecimal.valueOf(0.00015);
    private final BigDecimal threshold = BigDecimal.valueOf(0.00015);

    public Position mapNextPosition(NextPositionDTO nextPositionDTO)
    {
        return nextPositionDTO.getStart().nextPosition(nextPositionDTO.getAngle(), this.distance);
    }

    public BigDecimal mapDistanceTo(DistanceToDTO distanceToDTO)
    {
        return distanceToDTO.getPosition1().distanceTo(distanceToDTO.getPosition2());
    }

    public Boolean mapIsCloseTo(DistanceToDTO distanceToDTO)
    {
        return distanceToDTO.getPosition1().distanceTo(distanceToDTO.getPosition2()).compareTo(this.threshold) <= 0;
    }

    public int mapIsInRegion(InRegionDTO inRegionDTO)
    {
        if (!inRegionDTO.getRegion().isRegionComplete())
        {
            // Region incomplete, will cause the controller to throw a 400 error
            return -1;
        }
        else if (inRegionDTO.getRegion().containsPosition(inRegionDTO.getPosition()))
        {
            // Inside region
            return 1;
        }
        else
        {
            // Outside region
            return 0;
        }
    }

    public Drone mapDroneDTOToDrone(DroneDTO droneDTO)
    {
        return new Drone(
                droneDTO.getName(),
                droneDTO.getId(),
                droneDTO.getCapability().getCooling(),
                droneDTO.getCapability().getHeating(),
                droneDTO.getCapability().getCapacity(),
                droneDTO.getCapability().getMaxMoves(),
                droneDTO.getCapability().getCostPerMove(),
                droneDTO.getCapability().getCostInitial(),
                droneDTO.getCapability().getCostFinal()
        );
    }
    public DroneDTO mapDroneToDroneDTO(Drone drone)
    {
        return new DroneDTO(drone.getName(), drone.getId(), new CapabilityList(
                drone.getCooling(),
                drone.getHeating(),
                drone.getCapacity(),
                drone.getMaxMoves(),
                drone.getCostPerMove(),
                drone.getCostInitial(),
                drone.getCostFinal()
        ));
    }
    public MedDispatchRec mapMedDispatchRecDTOToMedDispatchRec(MedDispatchRecDTO medDispatchRecDTO)
    {
        return new MedDispatchRec(medDispatchRecDTO);
    }

    public ServicePoint servicePointDTOToServicePoint(ServicePointDTO servicePointDTO)
    {
        return new ServicePoint(servicePointDTO.getName(), servicePointDTO.getId(), new Position(servicePointDTO.getPosition().getLng(), servicePointDTO.getPosition().getLat()));
    }

    public Region restrictedAreaDTOToRegion(RestrictedAreaDTO restrictedAreaDTO)
    {
        return new Region(restrictedAreaDTO);
    }
}
