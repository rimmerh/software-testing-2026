package ilp.cw.ilp_cw2;

import java.math.BigDecimal;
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
        this.queries = medDispatchRecDTO.getRequirements().getQueries();
        this.capacity = medDispatchRecDTO.getRequirements().getCapacity();
        this.maxCost = medDispatchRecDTO.getRequirements().getMaxCost();

        this.deliveryPosition = new Position(BigDecimal.valueOf(medDispatchRecDTO.getDelivery().getLng()), BigDecimal.valueOf(medDispatchRecDTO.getDelivery().getLat()));
    }

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public List<Query> getQueries() {
        return queries;
    }

    public void setQueries(List<Query> queries) {
        this.queries = queries;
    }

    public double getMaxCost() {
        return maxCost;
    }

    public void setMaxCost(double maxCost) {
        this.maxCost = maxCost;
    }

    public Position getDeliveryPosition() {
        return deliveryPosition;
    }

    public void setDeliveryPosition(Position deliveryPosition) {
        this.deliveryPosition = deliveryPosition;
    }
}
