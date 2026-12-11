package ilp.cw.ilp_cw2;

import java.util.Arrays;
import java.util.List;

public class DeliveryFlightPath {
    private String deliveryID;
    private Position[] flightPath;

    public DeliveryFlightPath(String deliveryID, Position[] flightPath) {
        this.deliveryID = deliveryID;
        this.flightPath = flightPath;
    }
    public DeliveryFlightPath() {}

    public void hover()
    {
        List<Position> flightList = new java.util.ArrayList<>(Arrays.stream(flightPath).toList());
        flightList.add(flightList.getLast());
        flightPath = flightList.toArray(Position[]::new);
    }
    public double getCost(Drone drone)
    {
        return Arrays.stream(flightPath).count() * drone.getCostPerMove();
    }
    public String getDeliveryID() {
        return deliveryID;
    }

    public void setDeliveryID(String deliveryID) {
        this.deliveryID = deliveryID;
    }

    public Position[] getFlightPath() {
        return flightPath;
    }

    public void setFlightPath(Position[] flightPath) {
        this.flightPath = flightPath;
    }
}
