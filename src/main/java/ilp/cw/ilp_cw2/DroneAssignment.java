package ilp.cw.ilp_cw2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.stream;

public class DroneAssignment {
    private Drone drone;
    private Position servicePoint;
    private double currentCapacity;
    private int currentSteps;
    private double capacityLimit;
    private List<MedDispatchRec> assignments;
    boolean recall;

    public DroneAssignment(Drone d, Position servicePoint)
    {
        this.drone = d;
        this.servicePoint = servicePoint;
        this.currentCapacity = 0;
        this.currentSteps = 0;
        this.capacityLimit = d.getCapacity();
        this.assignments = new ArrayList<>();
        this.recall = false;
    }
    public void addAssignment(MedDispatchRec mdr)
    {
        assignments.add(mdr);
        currentCapacity += mdr.getCapacity();
        currentSteps += getStepIncrease(mdr);
    }

    private int getStepIncrease(MedDispatchRec mdr)
    {
        Position start;

        if (recall || assignments.isEmpty())
        {
            start = servicePoint;
            recall = false;
        }
        else
        {
            start = assignments.getLast().getDeliveryPosition();
        }
        return drone.stepsToTargetAndBack(start, mdr.getDeliveryPosition(), servicePoint);
    }

    public boolean canHandleAssignment(MedDispatchRec mdr)
    {
        boolean costCheck = currentSteps + getStepIncrease(mdr) < drone.getMaxMoves();
        boolean capCheck = (currentCapacity + mdr.getCapacity() <= drone.getCapacity());

        return costCheck && capCheck;
    }

    public double getCostTo(MedDispatchRec mdr)
    {
        return getStepIncrease(mdr) * drone.getCostPerMove() + drone.getCostFinal();
    }

    // This lets the object simulate a return to its service point
    public void recallDrone()
    {
        recall = true;
        currentSteps = 0;
        currentCapacity = 0;
    }

    public Drone getDrone() {
        return drone;
    }
    public void setDrone(Drone drone) {
        this.drone = drone;
    }
    public List<MedDispatchRec> getAssignments() {
        return assignments;
    }
    public void setAssignments(List<MedDispatchRec> assignments) {
        this.assignments = assignments;
    }
}
