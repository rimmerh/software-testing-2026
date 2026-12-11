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
    public Drone(DroneDTO dto)
    {
        this.name = dto.getName();
        this.id = String.valueOf(dto.getId());
        this.cooling = dto.getCooling();
        this.heating = dto.getHeating();
        this.capacity = dto.getCapacity();
        this.maxMoves = dto.getMaxMoves();
        this.costPerMove = dto.getCostPerMove();
        this.costInitial = dto.getCostInitial();
        this.costFinal = dto.getCostFinal();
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

    public String getId() {
        return id;
    }

    public Boolean getCooling() {
        return cooling;
    }

    public Boolean getHeating() {
        return heating;
    }

    public Double getCapacity() {
        return capacity;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public Double getCostPerMove() {
        return costPerMove;
    }

    public Double getCostInitial() {
        return costInitial;
    }

    public Double getCostFinal() {
        return costFinal;
    }}
