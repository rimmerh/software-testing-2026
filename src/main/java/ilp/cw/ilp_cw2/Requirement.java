package ilp.cw.ilp_cw2;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;

import java.util.ArrayList;
import java.util.List;

public class Requirement {
    @JsonProperty("cooling")
    private Boolean cooling;
    @JsonProperty("heating")
    private Boolean heating;
    @Min(0)
    @JsonProperty("capacity")
    private Double capacity;
    @Min(0)
    @JsonProperty("maxCost")
    private Double maxCost;

    public Requirement() {
    }
    public List<Query> accessQueries()
    {
        List<Query> queryList = new ArrayList<>();

        if (cooling != null) {
            queryList.add(new Query("cooling", "=", cooling.toString()));
        }

        if (heating != null) {
            queryList.add(new Query("heating", "=", heating.toString()));
        }

        if (capacity != null && capacity > 0) {
            queryList.add(new Query("capacity", ">=", String.valueOf(capacity)));
        }

        if (maxCost != null && maxCost > 0) {
            queryList.add(new Query("maxCost", "<=", String.valueOf(maxCost)));
        }

        return queryList;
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

    public Double getMaxCost() {
        return maxCost;
    }
    public void setMaxCost (Double maxCost) {
        this.maxCost = maxCost;
    }

}
