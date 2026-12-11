package ilp.cw.ilp_cw2;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.ArrayList;
import java.util.List;

public class Requirement {
    private Boolean cooling;
    private Boolean heating;
    @Min(0)
    private double capacity;
    @Min(0)
    private double maxCost;

    public Requirement() {
    }
    public List<Query> getQueries()
    {
        List<Query> queryList = new ArrayList<>();
        if (cooling != null)
        {
            queryList.add(new Query("cooling", "=", cooling.toString()));
        }

        if (heating != null)
        {
            queryList.add(new Query("heating", "=", heating.toString()));
        }

        if (capacity != 0)
        {
            queryList.add(new Query("capacity", ">=", String.valueOf(capacity)));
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

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(Double capacity) {
        this.capacity = capacity;
    }

    public double getMaxCost() {
        return maxCost;
    }
    public void setMaxMoves(int maxMoves) {
        this.maxCost = maxCost;
    }

}
