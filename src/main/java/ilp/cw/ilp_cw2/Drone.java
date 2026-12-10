package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

public class Drone {
    private String name;
    private String id;
    private Boolean cooling;
    private Boolean heating;
    private Double capacity;
    private int maxMoves;
    private Double costPerMove;
    private Double costInitial;
    private Double costFinal;

    // Default constructor - needed for Jackson deserialiser
    public Drone() {}
    public Drone(String name, int id, Boolean cooling, Boolean heating, Double capacity, int maxMoves, Double costPerMove, Double costInitial, Double costFinal) {
        this.name = name;
        this.id = String.valueOf(id);
        this.cooling = cooling;
        this.heating = heating;
        this.capacity = capacity;
        this.maxMoves = maxMoves;
        this.costPerMove = costPerMove;
        this.costInitial = costInitial;
        this.costFinal = costFinal;
    }

    public Drone(DroneDTO dto)
    {
        this.name = dto.getName();
        this.id = String.valueOf(dto.getId());
        this.cooling = dto.getCapability().getCooling();
        this.heating = dto.getCapability().getHeating();
        this.capacity = dto.getCapability().getCapacity();
        this.maxMoves = dto.getCapability().getMaxMoves();
        this.costPerMove = dto.getCapability().getCostPerMove();
        this.costInitial = dto.getCapability().getCostInitial();
        this.costFinal = dto.getCapability().getCostFinal();
    }
    public BigDecimal costToTarget(Position start, Position end)
    {
        BigDecimal distance = start.distanceTo(end);
        return distance.divide(BigDecimal.valueOf(0.00015), RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(costPerMove));
    }
    public int stepsToTargetAndBack(Position start, Position target, Position end)
    {
        BigDecimal distance = start.distanceTo(target).add(target.distanceTo(end));
        return distance.divide(BigDecimal.valueOf(0.00015), RoundingMode.DOWN).intValue();
    }

    // Takes the average distance between a drone's service point and all delivery points, then converts it into cost
    // Used to pick the "best" drone to use for task 5
    public BigDecimal getAverageScore(Position servicePoint, MedDispatchRec[] medDispatchRecs)
    {
        BigDecimal distanceScore = Arrays.stream(medDispatchRecs).map(mdr -> this.costToTarget(servicePoint, mdr.getDeliveryPosition())).reduce(BigDecimal.ZERO, BigDecimal::add);
        return distanceScore.add(BigDecimal.valueOf(costInitial)).add(BigDecimal.valueOf(costFinal));
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public Boolean getCooling() {
        return cooling;
    }

    public void setCooling(Boolean cooling) {
        this.cooling = cooling;
    }

    public Boolean getHeating() {
        return heating;
    }

    public void setHeating(Boolean heating) {
        this.heating = heating;
    }

    public Double getCapacity() {
        return capacity;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public void setMaxMoves(int maxMoves) {
        this.maxMoves = maxMoves;
    }

    public Double getCostPerMove() {
        return costPerMove;
    }

    public void setCostPerMove(Double costPerMove) {
        this.costPerMove = costPerMove;
    }

    public Double getCostInitial() {
        return costInitial;
    }

    public void setCostInitial(Double costInitial) {
        this.costInitial = costInitial;
    }

    public Double getCostFinal() {
        return costFinal;
    }

    public void setCostFinal(Double costFinal) {
        this.costFinal = costFinal;
    }
}
