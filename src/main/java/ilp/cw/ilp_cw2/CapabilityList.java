package ilp.cw.ilp_cw2;

public class CapabilityList {
    private Boolean cooling;
    private Boolean heating;
    private double capacity;
    private int maxMoves;
    private double costPerMove;
    private double costInitial;
    private double costFinal;

    public CapabilityList(Boolean cooling, Boolean heating, double capacity, int maxMoves, double costPerMove, double costInitial, double costFinal) {
        this.cooling = cooling;
        this.heating = heating;
        this.capacity = capacity;
        this.maxMoves = maxMoves;
        this.costPerMove = costPerMove;
        this.costInitial = costInitial;
        this.costFinal = costFinal;
    }

    public CapabilityList() {}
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

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }

    public int getMaxMoves() {
        return maxMoves;
    }

    public void setMaxMoves(int maxMoves) {
        this.maxMoves = maxMoves;
    }

    public double getCostPerMove() {
        return costPerMove;
    }

    public void setCostPerMove(double costPerMove) {
        this.costPerMove = costPerMove;
    }

    public double getCostInitial() {
        return costInitial;
    }

    public void setCostInitial(double costInitial) {
        this.costInitial = costInitial;
    }

    public double getCostFinal() {
        return costFinal;
    }

    public void setCostFinal(double costFinal) {
        this.costFinal = costFinal;
    }
}
