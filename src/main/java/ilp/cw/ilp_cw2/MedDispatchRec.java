package ilp.cw.ilp_cw2;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class MedDispatchRec {
    private String id;
    private LocalDate date;
    private LocalTime time;
    private List<Query> queries;
    private double capacity;
    private double maxCost;
    private Position deliveryPosition;

    public MedDispatchRec(MedDispatchRecDTO medDispatchRecDTO)
    {
        this.id = medDispatchRecDTO.getId();
        this.date = medDispatchRecDTO.getDate();
        this.time = medDispatchRecDTO.getTime();
        this.queries = medDispatchRecDTO.getRequirements().accessQueries();
        this.capacity = medDispatchRecDTO.getRequirements().getCapacity();
        this.maxCost = medDispatchRecDTO.getRequirements().getMaxCost();

        this.deliveryPosition = new Position(medDispatchRecDTO.getDestination().getLng(), medDispatchRecDTO.getDestination().getLat());
    }

    public double getCapacity() {
        return capacity;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public List<Query> getQueries() {
        return queries;
    }

    public double getMaxCost() {
        return maxCost;
    }
    public Position getDeliveryPosition() {
        return deliveryPosition;
    }
}
