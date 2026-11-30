package ilp.cw.ilp_cw2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class ServicePointDrones {
    private String servicePointId;
    private DroneAvailability[] drones;
    public Boolean hasDrone(String ID)
    {
        return Arrays.stream(drones).anyMatch(da -> da.getId().equals(ID));
    }
    public List<String> getAvailableDroneIDs(MedDispatchRec[] medDispatchRecs)
    {
        return Arrays.stream(drones).filter(da -> da.isAvailable(medDispatchRecs))
                .map(DroneAvailability::getId)
                .toList();
    }
    public String getServicePointId() {
        return servicePointId;
    }

    public void setServicePointId(String servicePointId) {
        this.servicePointId = servicePointId;
    }

    public DroneAvailability[] getDrones() {
        return drones;
    }

    public void setDrones(DroneAvailability[] drones) {
        this.drones = drones;
    }
}
