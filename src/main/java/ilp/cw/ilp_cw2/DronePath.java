package ilp.cw.ilp_cw2;

public class DronePath {
    private String droneId;
    private DeliveryFlightPath[] deliveries;

    public DronePath(String droneId, DeliveryFlightPath[] deliveries) {
        this.droneId = droneId;
        this.deliveries = deliveries;
    }
    public DronePath(){}

    public String getDroneId() {
        return droneId;
    }

    public void setDroneId(String droneId) {
        this.droneId = droneId;
    }

    public DeliveryFlightPath[] getDeliveries() {
        return deliveries;
    }

    public void setDeliveries(DeliveryFlightPath[] deliveries) {
        this.deliveries = deliveries;
    }
}
