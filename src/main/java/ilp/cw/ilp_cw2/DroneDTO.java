package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public class DroneDTO {
    @NotBlank
    private String name;
    @NotNull
    @Positive
    private int id;
    @NotNull
    private Boolean cooling;
    @NotNull
    private Boolean heating;
    @NotNull
    private double capacity;
    @NotNull
    @PositiveOrZero
    private int maxMoves;
    @NotNull
    @PositiveOrZero
    private double costPerMove;
    @NotNull
    @PositiveOrZero
    private double costInitial;
    @NotNull
    @PositiveOrZero
    private double costFinal;
    public DroneDTO(String name, int id) {
        this.name = name;
        this.id = id;
    }
    @JsonProperty("capability")
    private void unpackDestination(JsonNode capability)
    {
        this.cooling = capability.path("cooling").asBoolean();
        this.heating = capability.path("heating").asBoolean();
        this.capacity = capability.path("capacity").asDouble();
        this.maxMoves = capability.path("maxMoves").asInt();
        this.costInitial = capability.path("costInitial").asDouble();
        this.costPerMove = capability.path("costPerMove").asDouble();
        this.costFinal = capability.path("costFinal").asDouble();
    }

    // Default Jackson constructor
    public DroneDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Boolean getCooling() {
        return cooling;
    }

    public Boolean getHeating() {
        return heating;
    }

    public double getCapacity() {
        return capacity;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public double getCostPerMove() {
        return costPerMove;
    }

    public double getCostInitial() {
        return costInitial;
    }

    public double getCostFinal() {
        return costFinal;
    }
}
